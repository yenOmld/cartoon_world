package com.cartoonworld.controller;

import com.cartoonworld.common.Result;
import com.cartoonworld.dto.MessageResponse;
import com.cartoonworld.dto.SendMessageRequest;
import com.cartoonworld.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/messages")
@CrossOrigin
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping("/send")
    public Result<MessageResponse> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        try {
            MessageResponse response = messageService.sendMessage(request);
            return Result.success("发送成功", response);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    @GetMapping("/inbox")
    public Result<Page<MessageResponse>> getInbox(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<MessageResponse> inbox = messageService.getInbox(userId, page, size);
        return Result.success(inbox);
    }

    @GetMapping("/outbox")
    public Result<Page<MessageResponse>> getOutbox(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<MessageResponse> outbox = messageService.getOutbox(userId, page, size);
        return Result.success(outbox);
    }

    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return Result.success("标记成功", null);
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Long>> countUnread(@RequestParam Long userId) {
        long count = messageService.countUnread(userId);
        Map<String, Long> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }
}


