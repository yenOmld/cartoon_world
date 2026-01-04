package com.cartoonworld.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageResponse {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String senderName;
    private String receiverName;
    private String senderRole;
    private String receiverRole;
    private String subject;
    private String content;
    private Boolean read;
    private LocalDateTime createTime;
}


