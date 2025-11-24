package com.example.demo.controller;

import com.example.demo.common.JwtTokenUtil;
import com.example.demo.common.Result;
import com.example.demo.common.ResultCode;
import com.example.demo.dto.UserRegisterDTO;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器：处理登录请求，返回 JWT Token
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    // 登录接口（接收用户名密码，返回 Token）
    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody Map<String, String> loginParam) {
        String username = loginParam.get("username");
        String password = loginParam.get("password");

        try {
            // 1. 验证用户名密码（Spring Security 自动校验）
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            // 2. 生成 JWT Token
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            String token = jwtTokenUtil.generateToken(username);

            // 3. 返回 Token（前端存储，后续请求携带在 Authorization 头中）
            Map<String, String> result = new HashMap<>();
            result.put("token", token);
            result.put("username", username);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(ResultCode.BUSINESS_ERROR, "用户名或密码错误");
        }
    }

    // 新增：用户注册接口
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        try {
            boolean success = userService.register(registerDTO);
            return success ? Result.success() : Result.error(ResultCode.SYSTEM_ERROR, "注册失败");
        } catch (RuntimeException e) {
            // 捕获用户名已占用等业务异常
            return Result.error(ResultCode.BUSINESS_ERROR, e.getMessage());
        } catch (Exception e) {
            // 捕获系统异常
            return Result.error(ResultCode.SYSTEM_ERROR, "注册失败，请联系管理员");
        }
    }
}