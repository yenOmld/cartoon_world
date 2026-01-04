package com.cartoonworld.dto;

import lombok.Data;

@Data
public class UserSummaryResponse {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String role;
}


