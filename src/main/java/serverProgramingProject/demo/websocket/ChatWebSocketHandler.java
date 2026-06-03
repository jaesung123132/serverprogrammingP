package serverProgramingProject.demo.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import serverProgramingProject.demo.dto.ChatMessageDto;
import serverProgramingProject.demo.service.ChatService;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

  private static final Logger log = LoggerFactory.getLogger(ChatWebSocketHandler.class);

  private final WebSocketSessionRegistry registry;
  private final StatusBroadcaster statusBroadcaster;
  private final ChatService chatService;
  private final ObjectMapper objectMapper;

  public ChatWebSocketHandler(WebSocketSessionRegistry registry,
                              StatusBroadcaster statusBroadcaster,
                              ChatService chatService,
                              ObjectMapper objectMapper) {
    this.registry = registry;
    this.statusBroadcaster = statusBroadcaster;
    this.chatService = chatService;
    this.objectMapper = objectMapper;
  }

  @Override
  public void afterConnectionEstablished(WebSocketSession session) {
    Integer userId = currentUserId(session);
    if (userId == null) {
      return;
    }
    registry.addUserConnection(userId, session);
    log.info("[WS 서버] 유저 {} 접속", userId);

    statusBroadcaster.broadcastStatusToFriends(userId, true);
    statusBroadcaster.sendFriendStatusList(userId, session);
  }

  @Override
  protected void handleTextMessage(WebSocketSession session, TextMessage message) {
    Integer currentUserId = currentUserId(session);
    if (currentUserId == null) {
      return;
    }

    try {
      JsonNode data = objectMapper.readTree(message.getPayload());
      String type = textOrNull(data, "type");
      if (type == null) {
        return;
      }

      switch (type) {
        case "join" -> handleJoin(session, data);
        case "typing" -> handleTyping(session, currentUserId, data);
        case "chat" -> handleChat(session, currentUserId, data);
        default -> { /* 무시 */ }
      }
    } catch (Exception e) {
      log.error("[WS 서버] 메시지 처리 오류: {}", e.getMessage(), e);
    }
  }

  private void handleJoin(WebSocketSession session, JsonNode data) {
    Integer roomId = intOrNull(data, "roomId");
    if (roomId == null) {
      return;
    }
    registry.joinRoom(roomId, session);
  }

  private void handleTyping(WebSocketSession session, Integer currentUserId, JsonNode data)
      throws IOException {
    Integer roomId = intOrNull(data, "roomId");
    Boolean isTyping = data.hasNonNull("isTyping") ? data.get("isTyping").asBoolean() : null;
    if (roomId == null || isTyping == null) {
      return;
    }

    Map<String, Object> payload = new HashMap<>();
    payload.put("type", "typing_status");
    payload.put("senderId", currentUserId);
    payload.put("isTyping", isTyping);
    String json = objectMapper.writeValueAsString(payload);

    for (WebSocketSession client : registry.getRoomSessions(roomId)) {
      if (!client.equals(session) && client.isOpen()) {
        client.sendMessage(new TextMessage(json));
      }
    }
  }

  private void handleChat(WebSocketSession session, Integer currentUserId, JsonNode data)
      throws IOException {
    Integer roomId = intOrNull(data, "roomId");
    Integer recipientId = intOrNull(data, "recipientId");
    String content = textOrNull(data, "content");
    if (roomId == null || content == null) {
      return;
    }

    ChatMessageDto saved = chatService.saveIncomingMessage(roomId, currentUserId, content);

    // 같은 방에 있는 모든 세션에 전파
    Map<String, Object> payload = new HashMap<>();
    payload.put("type", "chat");
    payload.put("message_id", saved.messageId());
    payload.put("room_id", saved.roomId());
    payload.put("sender_id", saved.senderId());
    payload.put("content", saved.content());
    payload.put("created_at",
        saved.createdAt() != null ? saved.createdAt().toString() : null);
    String json = objectMapper.writeValueAsString(payload);

    Set<WebSocketSession> roomSessions = registry.getRoomSessions(roomId);
    for (WebSocketSession client : roomSessions) {
      if (client.isOpen()) {
        client.sendMessage(new TextMessage(json));
      }
    }

    // 방 밖에 있는 수신자에게는 새 메시지 알림 전송
    if (recipientId == null) {
      return;
    }
    Set<WebSocketSession> recipientSessions = registry.getUserSessions(recipientId);
    if (recipientSessions.isEmpty()) {
      return;
    }
    boolean recipientInRoom = recipientSessions.stream().anyMatch(roomSessions::contains);
    if (recipientInRoom) {
      return;
    }
    Map<String, Object> notify = new HashMap<>();
    notify.put("type", "new_message_notification");
    notify.put("senderId", currentUserId);
    String notifyJson = objectMapper.writeValueAsString(notify);
    for (WebSocketSession client : recipientSessions) {
      if (client.isOpen()) {
        client.sendMessage(new TextMessage(notifyJson));
      }
    }
  }

  @Override
  public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
    Integer userId = currentUserId(session);
    if (userId == null) {
      return;
    }
    boolean lastConnection = registry.removeUserConnection(userId, session);
    registry.removeFromAllRooms(session);
    if (lastConnection) {
      statusBroadcaster.broadcastStatusToFriends(userId, false);
    }
  }

  private Integer currentUserId(WebSocketSession session) {
    Object value = session.getAttributes().get("userId");
    if (value instanceof Integer i) {
      return i;
    }
    return null;
  }

  private static String textOrNull(JsonNode node, String field) {
    return node.hasNonNull(field) ? node.get(field).asText() : null;
  }

  private static Integer intOrNull(JsonNode node, String field) {
    return node.hasNonNull(field) ? node.get(field).asInt() : null;
  }
}
