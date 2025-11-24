package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.config.RabbitMqConfig;
import com.example.demo.entity.Goods;
import com.example.demo.entity.Order;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.service.rabbitmq.RabbitMqProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService{

    @Autowired
    private GoodsService goodsService;

    @Autowired
    private RabbitMqProducer rabbitMqProducer; // 注入消息生产者

    // 生成订单编号（规则：时间戳+UUID后8位）
    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return time + uuid;
    }

    // 创建订单（事务保证：创建订单+扣减库存原子操作）
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(Long userId, Long goodsId, Integer quantity) {
        Goods goods = goodsService.getById(goodsId);
        if (goods == null){
            throw new RuntimeException("商品不存在");
        }
        // 2. 校验库存
        if (quantity <= 0 || quantity > goods.getStock()) {
            throw new RuntimeException("购买数量不合法（库存不足或数量小于1）");
        }
        // 3. 生成订单编号
        String orderNo = generateOrderNo();
        // 4. 计算订单总价
        BigDecimal totalPrice = goods.getPrice().multiply(new BigDecimal(quantity));
        // 5. 创建订单记录
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setGoodsId(goodsId);
        order.setQuantity(quantity);
        order.setTotalPrice(totalPrice);
        order.setPayStatus(0); // 0-未支付
        boolean saveSuccess = save(order);
        // 6. 扣减商品库存
        boolean deductSuccess = goodsService.deductStock(goodsId, quantity);
        if (!deductSuccess) {
            throw new RuntimeException("库存扣减失败");
        }
        // 订单创建成功后，发送消息（异步通知）
        if (saveSuccess) {
            rabbitMqProducer.sendMessage(RabbitMqConfig.ORDER_CREATE_QUEUE, order.getOrderNo());
        }
        return orderNo; // 返回订单编号
    }

    // 模拟支付订单（更新支付状态+记录支付时间）
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(String orderNo) {
        Order order = getOrderByNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getPayStatus() == 1) {
            throw new RuntimeException("订单已支付，无需重复支付");
        }
        // 更新支付状态
        String payTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        int rows = baseMapper.updateOrderPayStatus(orderNo, 1, payTime);
        return rows > 0;
    }

    // 分页查询用户订单（带商品信息）
    @Override
    public Page<Order> pageUserOrders(Long userId, Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null ? 1 : pageNum;
        pageSize = pageSize == null ? 10 : pageSize;
        Page<Order> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectUserOrderPageWithGoods(page, userId, null);
    }

    @Override
    public Order getOrderByNo(String orderNo) {
        return baseMapper.selectOrderByNoWithGoods(orderNo);
    }
}
