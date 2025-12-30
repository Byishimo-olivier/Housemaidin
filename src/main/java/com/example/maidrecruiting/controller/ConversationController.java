package com.example.maidrecruiting.controller;

import com.example.maidrecruiting.domain.Conversation;
import com.example.maidrecruiting.domain.Message;
import com.example.maidrecruiting.service.ConversationService;
import com.example.maidrecruiting.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Conversation> open(@RequestBody OpenRequest req) {
        String me = SecurityUtils.getCurrentUserEmail();
        Conversation c = conversationService.createOrGetConversation(req.otherUserId, me);
        return ResponseEntity.ok(c);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Conversation>> myConversations() {
        String me = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(conversationService.listMyConversations(me));
    }

    @GetMapping("/{id}/messages")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Message>> messages(@PathVariable Integer id) {
        String me = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(conversationService.messagesInConversation(id, me));
    }

    @PostMapping("/{id}/messages")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Message> sendMessage(@PathVariable Integer id, @Valid @RequestBody SendRequest req) {
        String me = SecurityUtils.getCurrentUserEmail();
        return ResponseEntity.ok(conversationService.sendMessage(id, req.receiverId, req.content, me));
    }

    public static class OpenRequest {
        @NotNull
        public Integer otherUserId;
    }

    public static class SendRequest {
        @NotNull
        public Integer receiverId;
        @NotBlank
        public String content;
    }
}
