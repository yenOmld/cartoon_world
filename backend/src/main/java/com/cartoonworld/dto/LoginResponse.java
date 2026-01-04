package com.cartoonworld.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private Long userId;
    private String username;
    private String nickname;
    private String email;
    private String language;
    private String role;
}

