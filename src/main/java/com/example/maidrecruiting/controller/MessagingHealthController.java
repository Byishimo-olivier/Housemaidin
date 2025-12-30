package com.example.maidrecruiting.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class MessagingHealthController {

    private final org.springframework.context.ApplicationContext ctx;

    public MessagingHealthController(org.springframework.context.ApplicationContext ctx) {
        this.ctx = ctx;
    }

    @GetMapping("/api/messages/health")
    public ResponseEntity<Map<String, Object>> health() {
        // Report message subsystem availability and websocket/stomp status
        Map<String, Object> out = new HashMap<>();
        out.put("enabled", true);

        try {
            if (ctx.containsBean("webSocketMessageBrokerStats")) {
                Object stats = ctx.getBean("webSocketMessageBrokerStats");
                // reflectively invoke getWebSocketSessionCount if present
                try {
                    java.lang.reflect.Method m = stats.getClass().getMethod("getWebSocketSessionCount");
                    Object count = m.invoke(stats);
                    out.put("websocketSessions", count instanceof Number ? ((Number) count).intValue() : String.valueOf(count));
                } catch (NoSuchMethodException ns) {
                    out.put("websocketSessions", 0);
                }
                out.put("websocketDetails", stats.toString());
            } else {
                out.put("websocketSessions", 0);
                out.put("websocketDetails", "no-stats-available");
            }
        } catch (Exception e) {
            out.put("websocketSessions", 0);
            out.put("websocketDetails", "error-reading-stats");
        }

        return ResponseEntity.ok(out);
    }
}
