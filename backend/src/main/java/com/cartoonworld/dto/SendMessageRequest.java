package com.cartoonworld.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class SendMessageRequest {

    @NotNull(message = "发送者不能为空")
    private Long senderId;

    @NotNull(message = "接收者不能为空")
    private Long receiverId;

    @Size(max = 200, message = "主题长度不能超过200个字符")
    private String subject;

    @NotBlank(message = "消息内容不能为空")
    private String content;
}


