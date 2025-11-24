package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求参数（DTO：数据传输对象，用于接收前端请求参数）
 */
@Data
public class UserRegisterDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度必须在4-20个字符之间")
    private String username; // 用户名（唯一）

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password; // 明文密码（后端加密存储）

    @Size(max = 20, message = "昵称长度不能超过20个字符")
    private String nickname; // 昵称（可选）

    @Size(max = 11, message = "手机号格式不正确")
    private String phone; // 手机号（可选）
}