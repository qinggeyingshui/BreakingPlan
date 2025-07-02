package com.example.back.controller;

import com.example.back.util.ResponseResult;
import com.example.back.dto.UserLoginRequest;
import com.example.back.dto.UserRegisterRequest;
import com.example.back.entity.User;
import com.example.back.exception.BusinessException;
import com.example.back.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseResult<Map<String, Object>> register(@RequestBody @Valid UserRegisterRequest request) {
        try {
            // 验证请求参数
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return ResponseResult.failed("用户名不能为空");
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseResult.failed("密码不能为空");
            }
            if (request.getPassword().length() < 6) {
                return ResponseResult.failed("密码长度不能少于6位");
            }
            
            // 执行注册
            User user = userService.register(request);
            
            // 返回结果（不包含密码）
            Map<String, Object> result = new HashMap<>();
            result.put("id", user.getId());
            result.put("username", user.getUsername());
            result.put("role", user.getRole());
            result.put("email", user.getEmail());
            result.put("name", user.getName());
            result.put("createdAt", user.getCreatedAt());
            
            return ResponseResult.success(result, "注册成功");
            
        } catch (BusinessException e) {
            return ResponseResult.failed(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.failed("系统错误，请稍后重试");
        }
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseResult<Map<String, Object>> login(@RequestBody @Valid UserLoginRequest request) {
        try {
            // 验证请求参数
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return ResponseResult.failed("用户名不能为空");
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseResult.failed("密码不能为空");
            }
            
            // 执行登录
            String token = userService.login(request);
            
            // 获取用户信息
            User user = userService.findByUsername(request.getUsername());
            
            // 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("user", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "role", user.getRole(),
                "email", user.getEmail(),
                "name", user.getName()
            ));
            
            return ResponseResult.success(result, "登录成功");
            
        } catch (BusinessException e) {
            return ResponseResult.failed(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.failed("系统错误，请稍后重试");
        }
    }
    
    /**
     * 检查用户名是否可用
     */
    @GetMapping("/check-username")
    public ResponseResult<Boolean> checkUsername(@RequestParam String username) {
        try {
            boolean exists = userService.isUsernameExists(username);
            return ResponseResult.success(!exists, exists ? "用户名已存在" : "用户名可用");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.failed("系统错误，请稍后重试");
        }
    }
    
    /**
     * 检查邮箱是否可用
     */
    @GetMapping("/check-email")
    public ResponseResult<Boolean> checkEmail(@RequestParam String email) {
        try {
            boolean exists = userService.isEmailExists(email);
            return ResponseResult.success(!exists, exists ? "邮箱已存在" : "邮箱可用");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.failed("系统错误，请稍后重试");
        }
    }
}