package ru.skillbox.socialnetwork.dialog.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final SessionRegistry sessionRegistry;

    public ChatWebSocketHandler(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }


    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String token = extractToken(session);
        System.out.println("WebSocket connection established with token: " + token);
    }

    private String extractToken(WebSocketSession session) {
        String cookieHeader = session.getHandshakeHeaders().getFirst("Cookie");

        if (cookieHeader == null) {
            return null;
        }

        String[] cookies = cookieHeader.split(";");

        for (String cookie : cookies) {
            cookie = cookie.trim();
            if (cookie.startsWith("jwt=")) {
                return cookie.substring(4);
            }
        }

        return null;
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

    }
}
