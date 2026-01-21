package com.example.basews.handler;

import com.example.basews.manager.WebSocketSessionManager;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.stereotype.Component;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);
    private final WebSocketSessionManager sessionManager;

    public NotificationWebSocketHandler(WebSocketSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId == null) {
            log.warn("WebSocket session missing userId attribute; closing");
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        sessionManager.register(userId, session);
        log.info("User {} connected to WebSocket", userId);
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        // no-op: we only push server-side notifications
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            sessionManager.remove(userId, session);
            log.info("User {} disconnected from WebSocket", userId);
        }
    }
}

