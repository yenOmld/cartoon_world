package com.cartoonworld.service;

import com.cartoonworld.dto.MessageResponse;
import com.cartoonworld.dto.SendMessageRequest;
import com.cartoonworld.entity.Message;
import com.cartoonworld.entity.User;
import com.cartoonworld.repository.MessageRepository;
import com.cartoonworld.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public MessageResponse sendMessage(SendMessageRequest request) {
        User sender = userRepository.findById(request.getSenderId())
                .orElseThrow(() -> new IllegalArgumentException("发送者不存在"));
        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> new IllegalArgumentException("接收者不存在"));

        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException("不能给自己发送消息");
        }

        if (sender.getRole().equals(receiver.getRole())) {
            throw new IllegalArgumentException("只能在用户和管理员之间互发消息");
        }

        Message message = new Message();
        message.setSenderId(sender.getId());
        message.setReceiverId(receiver.getId());
        message.setSenderRole(sender.getRole());
        message.setReceiverRole(receiver.getRole());
        message.setSubject(request.getSubject());
        message.setContent(request.getContent());
        message.setRead(false);

        Message saved = messageRepository.save(message);
        return convertToResponse(saved, sender, receiver);
    }

    public Page<MessageResponse> getInbox(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        Page<Message> messagePage = messageRepository.findByReceiverIdOrderByCreateTimeDesc(userId, pageable);
        return convertPage(messagePage);
    }

    public Page<MessageResponse> getOutbox(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1));
        Page<Message> messagePage = messageRepository.findBySenderIdOrderByCreateTimeDesc(userId, pageable);
        return convertPage(messagePage);
    }

    @Transactional
    public void markAsRead(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("消息不存在"));
        message.setRead(true);
        messageRepository.save(message);
    }

    public long countUnread(Long userId) {
        return messageRepository.countByReceiverIdAndReadIsFalse(userId);
    }

    private Page<MessageResponse> convertPage(Page<Message> messagePage) {
        List<Long> userIds = messagePage.getContent().stream()
                .flatMap(msg -> Arrays.asList(msg.getSenderId(), msg.getReceiverId()).stream())
                .distinct()
                .collect(Collectors.toList());

        Map<Long, User> userMap = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));

        List<MessageResponse> responses = messagePage.getContent().stream()
                .map(msg -> convertToResponse(msg,
                        userMap.get(msg.getSenderId()),
                        userMap.get(msg.getReceiverId())))
                .collect(Collectors.toList());

        return new PageImpl<>(responses, messagePage.getPageable(), messagePage.getTotalElements());
    }

    private MessageResponse convertToResponse(Message message, User sender, User receiver) {
        MessageResponse response = new MessageResponse();
        response.setId(message.getId());
        response.setSenderId(message.getSenderId());
        response.setReceiverId(message.getReceiverId());
        response.setSenderRole(message.getSenderRole());
        response.setReceiverRole(message.getReceiverRole());
        response.setSubject(message.getSubject());
        response.setContent(message.getContent());
        response.setRead(message.getRead());
        response.setCreateTime(message.getCreateTime());
        response.setSenderName(displayName(sender));
        response.setReceiverName(displayName(receiver));
        return response;
    }

    private String displayName(User user) {
        if (user == null) {
            return "未知用户";
        }
        return user.getNickname() != null && !user.getNickname().isEmpty()
                ? user.getNickname()
                : user.getUsername();
    }
}


