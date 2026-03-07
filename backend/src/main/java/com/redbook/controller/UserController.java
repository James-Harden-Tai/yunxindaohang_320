package com.redbook.controller;

import com.redbook.dto.ApiResponse;
import com.redbook.dto.LoginRequest;
import com.redbook.dto.RegisterRequest;
import com.redbook.dto.UserUpdateRequest;
import com.redbook.entity.User;
import com.redbook.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        try {
            Map<String, Object> result = userService.register(request);
            return ApiResponse.success("注册成功", result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody LoginRequest request) {
        try {
            Map<String, Object> result = userService.login(request);
            return ApiResponse.success("登录成功", result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/info/{userId}")
    public ApiResponse<Map<String, Object>> getUserInfo(@PathVariable Long userId) {
        try {
            Map<String, Object> result = userService.getUserInfo(userId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @PutMapping("/edit")
    public ApiResponse<User> updateUser(HttpServletRequest request, @RequestBody UserUpdateRequest userRequest) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            User user = userService.updateUser(userId, userRequest);
            return ApiResponse.success("修改成功", user);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
    
    @GetMapping("/current")
    public ApiResponse<User> getCurrentUser(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("currentUserId");
            if (userId == null) {
                return ApiResponse.error(401, "请先登录");
            }
            User user = userService.getUserById(userId);
            return ApiResponse.success(user);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
