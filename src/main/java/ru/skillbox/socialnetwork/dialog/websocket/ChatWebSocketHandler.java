package ru.skillbox.socialnetwork.dialog.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import ru.skillbox.socialnetwork.dialog.config.security.SecurityService;

import java.io.IOException;
import java.util.UUID;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final SessionRegistry sessionRegistry;
    private final SecurityService securityService;

    public ChatWebSocketHandler(SessionRegistry sessionRegistry, SecurityService securityService) {
        this.sessionRegistry = sessionRegistry;
        this.securityService = securityService;
    }


    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String userId = getUserId(session);

        sessionRegistry.addSession(userId, session);

        System.out.println("User connected " + userId);
    }


    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode json = objectMapper.readTree(message.getPayload());
        String type = json.get("type").asText();
        String recipientId = json.get("recipientId").asText();

        if ("MESSAGE".equals(type)) {
            sendToUser(recipientId, message.getPayload());
        }
    }

    private void sendToUser(String userId, String payload) throws IOException {
        WebSocketSession ws = sessionRegistry.getSession(userId);
        if (ws != null && ws.isOpen()) {
            ws.sendMessage(new TextMessage(payload));
        }
    }


    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String userId = getUserId(session);
        sessionRegistry.removeSession(userId);
        System.out.println("User disconnected: " + userId);
    }


    private String getUserId(WebSocketSession session) {
        UUID currentUserId = securityService.getCurrentUserIdOrThrow();
        return currentUserId.toString();
    }
}
