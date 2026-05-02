package com.lzwq.offers_backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketHandler extends TextWebSocketHandler {

    // 存储token与WebSocketSession的映射
    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 连接建立时，获取token参数
        String token = (String) session.getAttributes().get("token");
        if (token != null) {
            sessions.put(token, session);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        // 处理客户端发送的消息
        String payload = message.getPayload();
        Map<String, String> messageMap = objectMapper.readValue(payload, Map.class);
        
        String token = messageMap.get("token");
        String type = messageMap.get("type");
        
        if (token != null && "register".equals(type)) {
            // 注册token与session的映射
            sessions.put(token, session);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) throws Exception {
        // 连接关闭时，移除session
        sessions.entrySet().removeIf(entry -> entry.getValue().equals(session));
    }

    /**
     * 发送消息给指定token的客户端
     * @param token 二维码token
     * @param message 消息内容
     */
    public static void sendMessage(String token, Object message) {
        WebSocketSession session = sessions.get(token);
        if (session != null && session.isOpen()) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                String jsonMessage = mapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(jsonMessage));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
