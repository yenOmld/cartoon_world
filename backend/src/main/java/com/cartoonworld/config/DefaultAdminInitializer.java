package com.cartoonworld.config;

import com.cartoonworld.entity.User;
import com.cartoonworld.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DefaultAdminInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.default-admin.username:admin}")
    private String defaultAdminUsername;

    @Value("${app.default-admin.email:admin@example.com}")
    private String defaultAdminEmail;

    @Value("${app.default-admin.password:Admin@123}")
    private String defaultAdminPassword;

    @Override
    public void run(String... args) {
        boolean hasAdmin = !userRepository.findByRole("ADMIN").isEmpty();
        if (hasAdmin) {
            return;
        }

        userRepository.findByUsername(defaultAdminUsername).map(user -> {
            if (!"ADMIN".equals(user.getRole())) {
                user.setRole("ADMIN");
                userRepository.save(user);
            }
            return user;
        }).orElseGet(() -> {
            User admin = new User();
            admin.setUsername(defaultAdminUsername);
            admin.setEmail(defaultAdminEmail);
            admin.setPassword(passwordEncoder.encode(defaultAdminPassword));
            admin.setNickname("系统管理员");
            admin.setLanguage("zh-CN");
            admin.setStatus("ACTIVE");
            admin.setRole("ADMIN");
            return userRepository.save(admin);
        });
    }
}


