package com.cartoonworld.repository;

import com.cartoonworld.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    Page<Message> findByReceiverIdOrderByCreateTimeDesc(Long receiverId, Pageable pageable);
    Page<Message> findBySenderIdOrderByCreateTimeDesc(Long senderId, Pageable pageable);
    long countByReceiverIdAndReadIsFalse(Long receiverId);
}


