package com.cartoonworld.service;

import com.cartoonworld.dto.LoginRequest;
import com.cartoonworld.dto.LoginResponse;
import com.cartoonworld.dto.RegisterRequest;
import com.cartoonworld.dto.UserSummaryResponse;
import com.cartoonworld.entity.User;
import com.cartoonworld.repository.UserRepository;
import com.cartoonworld.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 用户注册
     */
    @Transactional
    public User register(RegisterRequest request) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("邮箱已被注册");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setLanguage("zh-CN");
        user.setStatus("ACTIVE");
        user.setRole("USER");

        return userRepository.save(user);
    }

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        // 查找用户（支持用户名或邮箱登录）
        Optional<User> userOpt = userRepository.findByUsername(request.getUsernameOrEmail());
        if (!userOpt.isPresent()) {
            userOpt = userRepository.findByEmail(request.getUsernameOrEmail());
        }

        if (!userOpt.isPresent()) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        User user = userOpt.get();

        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("USER");
            userRepository.save(user);
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        // 检查用户状态
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new IllegalArgumentException("账户已被禁用");
        }

        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setEmail(user.getEmail());
        response.setLanguage(user.getLanguage());
        response.setRole(user.getRole());

        return response;
    }

    /**
     * 根据ID获取用户信息
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    /**
     * 根据用户名获取用户信息
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }

    public List<UserSummaryResponse> getUsersByRole(String role) {
        return userRepository.findByRole(role).stream()
                .map(user -> {
                    UserSummaryResponse summary = new UserSummaryResponse();
                    summary.setId(user.getId());
                    summary.setUsername(user.getUsername());
                    summary.setNickname(user.getNickname());
                    summary.setEmail(user.getEmail());
                    summary.setRole(user.getRole());
                    return summary;
                }).collect(Collectors.toList());
    }
}

