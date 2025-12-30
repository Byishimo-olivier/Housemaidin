package com.example.maidrecruiting.service;

import com.example.maidrecruiting.domain.Conversation;
import com.example.maidrecruiting.domain.Message;
import com.example.maidrecruiting.domain.User;
import com.example.maidrecruiting.repository.ConversationRepository;
import com.example.maidrecruiting.repository.MessageRepository;
import com.example.maidrecruiting.repository.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final SimpMessagingTemplate messagingTemplate;

    public ConversationService(ConversationRepository conversationRepository, MessageRepository messageRepository, UserRepository userRepository, NotificationService notificationService, SimpMessagingTemplate messagingTemplate) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public Conversation createOrGetConversation(Integer otherUserId, String currentUserEmail) {
        User me = userRepository.findByEmail(currentUserEmail).orElseThrow(() -> new IllegalArgumentException("User not found"));
        User other = userRepository.findById(otherUserId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        // try find existing in either order
        return conversationRepository.findByUser1AndUser2(me, other)
                .or(() -> conversationRepository.findByUser1AndUser2(other, me))
                .orElseGet(() -> conversationRepository.save(Conversation.builder().user1(me).user2(other).build()));
    }

    public List<Conversation> listMyConversations(String currentUserEmail) {
        User me = userRepository.findByEmail(currentUserEmail).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return conversationRepository.findByUser1OrUser2OrderByUpdatedAtDesc(me, me);
    }

    public List<Message> messagesInConversation(Integer conversationId, String currentUserEmail) {
        Conversation conv = conversationRepository.findById(conversationId).orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        User me = userRepository.findByEmail(currentUserEmail).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!conv.getUser1().getId().equals(me.getId()) && !conv.getUser2().getId().equals(me.getId())) throw new SecurityException("Not allowed");
        return messageRepository.findByConversationOrderByCreatedAtAsc(conv);
    }

    @Transactional
    public Message sendMessage(Integer conversationId, Integer receiverId, String content, String senderEmail) {
        Conversation conv = conversationRepository.findById(conversationId).orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
        User sender = userRepository.findByEmail(senderEmail).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!conv.getUser1().getId().equals(sender.getId()) && !conv.getUser2().getId().equals(sender.getId()))
            throw new SecurityException("Not allowed");

        User receiver = userRepository.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        // validate receiver participates:
        if (!receiver.getId().equals(conv.getUser1().getId()) && !receiver.getId().equals(conv.getUser2().getId()))
            throw new IllegalArgumentException("Receiver not part of this conversation");

        Message msg = Message.builder()
                .conversation(conv)
                .sender(sender)
                .receiver(receiver)
                .content(content)
                .isRead(false)
                .build();

        Message saved = messageRepository.save(msg);

        // now update conversation from saved message
        // Do NOT store plaintext previews — mark that the message is encrypted
        conv.setLastMessage("[Encrypted message]");
        conv.setLastMessageAt(saved.getCreatedAt());
        conversationRepository.save(conv);

        // Avoid including message content in notifications since server cannot decrypt
        notificationService.createNotification(receiver.getId(), com.example.maidrecruiting.domain.enums.NotificationType.MESSAGE, "New encrypted message from " + sender.getEmail(), null, saved.getId());

        // send the saved ciphertext to the recipient over WebSocket (to their /user/queue/messages)
        try {
            messagingTemplate.convertAndSendToUser(receiver.getEmail(), "/queue/messages", saved);
        } catch (Exception ex) {
            // log but do not fail the send operation
            org.slf4j.LoggerFactory.getLogger(ConversationService.class).debug("Failed to send websocket message: {}", ex.getMessage());
        }

        return saved;
    }
}
