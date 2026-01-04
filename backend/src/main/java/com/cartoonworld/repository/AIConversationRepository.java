package com.cartoonworld.repository;

import com.cartoonworld.entity.AIConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIConversationRepository extends JpaRepository<AIConversation, Long> {
    Page<AIConversation> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);
    List<AIConversation> findByUserIdOrderByCreateTimeDesc(Long userId);
}

