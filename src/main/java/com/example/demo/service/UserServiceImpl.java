package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.config.RabbitMqConfig;
import com.example.demo.dto.UserRegisterDTO;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.rabbitmq.RabbitMqProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RabbitMqProducer rabbitMqProducer; // 注入消息生产者

    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    // 新增：用户注册逻辑
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(UserRegisterDTO registerDTO) {
        // 1. 校验用户名是否已存在（唯一约束）
        User existingUser = getByUsername(registerDTO.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已被占用");
        }

        // 2. 密码加密（BCrypt 算法，不可逆）
        String encryptedPassword = new BCryptPasswordEncoder().encode(registerDTO.getPassword());

        // 3. 构建 User 实体（映射数据库表）
        User newUser = new User();
        newUser.setUsername(registerDTO.getUsername());
        newUser.setPassword(encryptedPassword); // 存储加密后的密码
        newUser.setNickname(registerDTO.getNickname());
        newUser.setPhone(registerDTO.getPhone());

        // 4. 保存到数据库（BaseMapper 继承的方法）
        boolean saveSuccess = save(newUser);

        // 5. 注册成功后，发送 RabbitMQ 消息（异步执行，不影响注册主流程）
        if (saveSuccess) {
            // 消息内容：可传用户ID、用户名等（示例传用户对象）
            rabbitMqProducer.sendMessage(RabbitMqConfig.USER_REGISTER_QUEUE, newUser);
        }
        return saveSuccess;
    }
}