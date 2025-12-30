package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.Conversation;
import com.example.maidrecruiting.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Integer> {
    List<Conversation> findByUser1OrUser2OrderByUpdatedAtDesc(User user1, User user2);
    Optional<Conversation> findByUser1AndUser2(User user1, User user2);
}
