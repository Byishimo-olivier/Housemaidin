package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.Conversation;
import com.example.maidrecruiting.domain.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Integer> {
    List<Message> findByConversationOrderByCreatedAtAsc(Conversation conversation);
}
