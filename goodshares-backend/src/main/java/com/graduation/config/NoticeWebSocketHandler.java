package com.graduation.config;

import com.graduation.service.impl.NoticeRealtimeService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import javax.annotation.Resource;

@Component
public class NoticeWebSocketHandler extends TextWebSocketHandler {

    @Resource
    private WebSocketSessionRegistry webSocketSessionRegistry;
    @Resource
    private NoticeRealtimeService noticeRealtimeService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Integer userId = getUserId(session);
        if (userId == null) {
            closeQuietly(session, CloseStatus.NOT_ACCEPTABLE.withReason("Missing user identity"));
            return;
        }
        webSocketSessionRegistry.register(userId, session);
        noticeRealtimeService.pushSnapshot(userId);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        if ("PING".equalsIgnoreCase(message.getPayload())) {
            session.sendMessage(new TextMessage("PONG"));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        webSocketSessionRegistry.unregister(getUserId(session), session);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        webSocketSessionRegistry.unregister(getUserId(session), session);
        closeQuietly(session, CloseStatus.SERVER_ERROR);
    }

    private Integer getUserId(WebSocketSession session) {
        Object value = session.getAttributes().get("userId");
        return value instanceof Integer ? (Integer) value : null;
    }

    private void closeQuietly(WebSocketSession session, CloseStatus status) {
        try {
            if (session.isOpen()) {
                session.close(status);
            }
        } catch (Exception ignored) {
        }
    }
}
