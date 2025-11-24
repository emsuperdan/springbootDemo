package com.example.demo.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component // 必须交给 Spring 管理，否则不生效
public class MyMetaObjectHandler implements MetaObjectHandler {

    // 插入操作时填充
    @Override
    public void insertFill(MetaObject metaObject) {
        // 填充 createTime 为当前时间
        strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        // 填充 updateTime 为当前时间（插入时和 createTime 一致）
        strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }

    // 更新操作时填充
    @Override
    public void updateFill(MetaObject metaObject) {
        // 仅更新 updateTime 为当前时间
        strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}