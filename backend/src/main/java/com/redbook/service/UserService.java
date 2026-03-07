package com.redbook.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.redbook.dto.LoginRequest;
import com.redbook.dto.RegisterRequest;
import com.redbook.dto.UserUpdateRequest;
import com.redbook.entity.User;
import com.redbook.repository.UserRepository;
import com.redbook.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public Map<String, Object> register(RegisterRequest request) {
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("手机号已注册");
        }
        if (userRepository.existsByNickname(request.getNickname())) {
            throw new RuntimeException("昵称已存在");
        }
        
        User user = new User();
        user.setPhone(request.getPhone());
        user.setPassword(DigestUtil.md5Hex(request.getPassword()));
        user.setNickname(request.getNickname());
        user = userRepository.save(user);
        
        String token = jwtUtil.generateToken(user.getUserId());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }
    
    public Map<String, Object> login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByPhone(request.getPhone());
        if (userOpt.isEmpty()) {
            throw new RuntimeException("用户不存在");
        }
        
        User user = userOpt.get();
        if (!user.getPassword().equals(DigestUtil.md5Hex(request.getPassword()))) {
            throw new RuntimeException("密码错误");
        }
        
        if (user.getStatus() == 1) {
            throw new RuntimeException("账号已被禁用");
        }
        
        String token = jwtUtil.generateToken(user.getUserId());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }
    
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
    
    public User updateUser(Long userId, UserUpdateRequest request) {
        User user = getUserById(userId);
        
        if (request.getNickname() != null && !request.getNickname().equals(user.getNickname())) {
            if (userRepository.existsByNickname(request.getNickname())) {
                throw new RuntimeException("昵称已存在");
            }
            user.setNickname(request.getNickname());
        }
        
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getIntro() != null) {
            user.setIntro(request.getIntro());
        }
        if (request.getBackgroundImage() != null) {
            user.setBackgroundImage(request.getBackgroundImage());
        }
        
        return userRepository.save(user);
    }
    
    public Map<String, Object> getUserInfo(Long userId) {
        User user = getUserById(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        return result;
    }
}
