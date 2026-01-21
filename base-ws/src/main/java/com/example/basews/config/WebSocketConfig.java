package com.example.basews.config;

import com.example.basews.ws.JwtHandshakeInterceptor;
import com.example.basews.handler.NotificationWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final JwtHandshakeInterceptor handshakeInterceptor;
    private final NotificationWebSocketHandler webSocketHandler;

    public WebSocketConfig(JwtHandshakeInterceptor handshakeInterceptor,
                           NotificationWebSocketHandler webSocketHandler) {
        this.handshakeInterceptor = handshakeInterceptor;
        this.webSocketHandler = webSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(webSocketHandler, "/ws")
            .setAllowedOriginPatterns("*")
            .addInterceptors(handshakeInterceptor);
    }
}
