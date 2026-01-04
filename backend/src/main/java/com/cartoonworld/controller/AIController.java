package com.cartoonworld.controller;

import com.cartoonworld.common.Result;
import com.cartoonworld.entity.AIConversation;
import com.cartoonworld.repository.AIConversationRepository;
import com.cartoonworld.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
@CrossOrigin
public class AIController {

    @Autowired
    private AIService aiService;

    @Autowired
    private AIConversationRepository conversationRepository;

    /**
     * AI问答 - 支持上下文联系和角色设定
     */
    @PostMapping("/chat")
    public Result<Map<String, String>> chat(
            @RequestBody Map<String, String> request,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        String question = request.get("question");
        if (question == null || question.trim().isEmpty()) {
            return Result.error("问题不能为空");
        }

        try {
            // 从token中获取用户ID（如果已登录）
            Long userId = null;
            
            // 简化版token解析逻辑，实际项目中应实现完整的JWT解析
            if (token != null && token.startsWith("Bearer ")) {
                String tokenValue = token.substring(7); // 去掉 "Bearer " 前缀
                // 注意：这里我们不能直接使用token的哈希码，因为它可能对应不到users表中的真实ID
                // 对于已登录用户，这里应该使用JWT解析库获取真实的用户ID
                // 为了演示，我们将暂时使用NULL，但保留token检查逻辑
                // userId = 从JWT中解析的真实用户ID;
                // 由于没有JWT解析实现，我们暂时仍使用NULL
            }
            // 未登录用户保持userId为NULL，这样可以避免违反外键约束
            // 注意：这种实现方式会导致所有未登录用户共享相同的对话上下文
            
            // 调用增强版AI服务，支持上下文联系和角色设定
            String answer = aiService.chat(question, userId);

            Map<String, String> response = new HashMap<>();
            response.put("question", question);
            response.put("answer", answer);
            response.put("hasContext", "true"); // 标识当前已支持上下文联系
            response.put("hasRoleSetting", "true"); // 标识当前已支持角色设定

            return Result.success(response);
        } catch (Exception e) {
            return Result.error("AI服务调用失败: " + e.getMessage());
        }
    }

    /**
     * 获取对话历史（需要认证）
     */
    @GetMapping("/conversations")
    public Result<Page<AIConversation>> getConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        // TODO: 从token中获取用户ID（需要实现JWT拦截器）
        Long userId = null;
        
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<AIConversation> conversations = conversationRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable);
        return Result.success(conversations);
    }
}

