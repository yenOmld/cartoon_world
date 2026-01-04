package com.cartoonworld.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cartoonworld.entity.AIConversation;
import com.cartoonworld.repository.AIConversationRepository;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AIService {

    @Autowired
    private AIConversationRepository conversationRepository;

    @Value("${ai.provider}")
    private String provider;

    @Value("${ai.zhipu.api-key}")
    private String zhipuApiKey;

    @Value("${ai.zhipu.api-url}")
    private String zhipuApiUrl;

    /**
     * 调用AI API获取回答，支持上下文联系和角色设定
     */
    public String chat(String question, Long userId) {
        String answer;
        
        try {
            // 获取最近的对话历史（例如最近5轮对话）
            List<AIConversation> history = new ArrayList<>();
            
            if (userId != null) {
                // 已登录用户：按用户ID查询历史对话
                history = conversationRepository.findByUserIdOrderByCreateTimeDesc(userId)
                        .stream()
                        .limit(5) // 获取最近5条记录
                        .collect(Collectors.toList());
            } else {
                // 未登录用户：获取最近的匿名对话历史
                // 这里查询所有userId为null的对话，并限制数量
                // 注意：这会导致所有未登录用户共享相同的对话上下文
                // 生产环境中应使用会话ID或其他方式来区分匿名用户
                history = conversationRepository.findAll()
                        .stream()
                        .filter(conv -> conv.getUserId() == null)
                        .sorted(Comparator.comparing(AIConversation::getCreateTime).reversed())
                        .limit(5) // 获取最近5条匿名对话
                        .collect(Collectors.toList());
            }
            
            // 反转列表，使对话顺序正确
            Collections.reverse(history);
            
            if ("zhipu".equals(provider)) {
                answer = callZhipuAI(question, history);
            } else {
                throw new IllegalArgumentException("不支持的AI服务提供商: " + provider);
            }

            // 保存对话记录
            AIConversation conversation = new AIConversation();
            conversation.setUserId(userId);
            conversation.setQuestion(question);
            conversation.setAnswer(answer);
            conversationRepository.save(conversation);

            return answer;
        } catch (Exception e) {
            throw new RuntimeException("AI服务调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 调用智谱AI API，支持上下文和角色设定
     */
    private String callZhipuAI(String question, List<AIConversation> history) throws Exception {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(zhipuApiUrl);

        // 设置请求头
        httpPost.setHeader("Authorization", "Bearer " + zhipuApiKey);
        httpPost.setHeader("Content-Type", "application/json");

        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "glm-4");
        
        // 创建消息列表
        List<Map<String, String>> messages = new ArrayList<>();
        
        // 添加角色设定（system prompt）
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", "你叫漫漫是一个专业的动漫、游戏和影视内容专家，熟悉各种动漫作品、游戏和电影。请用热情而专业的口吻回答用户的问题，提供准确的信息和有趣的见解。如果用户询问动漫、游戏或影视相关内容，请充分发挥你的专业知识。");
        messages.add(systemMessage);
        
        // 添加历史对话记录（上下文）
        for (AIConversation conv : history) {
            // 添加历史用户问题
            Map<String, String> historyUserMessage = new HashMap<>();
            historyUserMessage.put("role", "user");
            historyUserMessage.put("content", conv.getQuestion());
            messages.add(historyUserMessage);
            
            // 添加历史AI回答
            Map<String, String> historyAssistantMessage = new HashMap<>();
            historyAssistantMessage.put("role", "assistant");
            historyAssistantMessage.put("content", conv.getAnswer());
            messages.add(historyAssistantMessage);
        }
        
        // 添加当前用户消息
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", question);
        messages.add(userMessage);
        
        requestBody.put("messages", messages);

        StringEntity entity = new StringEntity(
            JSON.toJSONString(requestBody),
            StandardCharsets.UTF_8
        );
        httpPost.setEntity(entity);

        // 执行请求
        try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
            HttpEntity responseEntity = response.getEntity();
            String responseString = EntityUtils.toString(responseEntity, StandardCharsets.UTF_8);

            // 解析响应
            JSONObject jsonResponse = JSON.parseObject(responseString);
            
            if (jsonResponse.containsKey("error")) {
                throw new RuntimeException("AI API错误: " + jsonResponse.getString("error"));
            }

            // 提取回答内容
            return jsonResponse.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");
        } finally {
            httpClient.close();
        }
    }
}

