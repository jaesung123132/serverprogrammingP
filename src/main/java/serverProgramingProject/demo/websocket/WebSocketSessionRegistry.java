package serverProgramingProject.demo.websocket;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

@Component
public class WebSocketSessionRegistry {

  // userId -> 동시 접속한 세션들
  private final Map<Integer, Set<WebSocketSession>> userConnections = new ConcurrentHashMap<>();

  // roomId -> 해당 방을 구독중인 세션들
  private final Map<Integer, Set<WebSocketSession>> chatRooms = new ConcurrentHashMap<>();

  public void addUserConnection(Integer userId, WebSocketSession session) {
    userConnections
        .computeIfAbsent(userId, k -> Collections.newSetFromMap(new ConcurrentHashMap<>()))
        .add(session);
  }

  // 세션 제거 후 해당 사용자에게 더 이상 연결이 남아있지 않으면 true 반환
  public boolean removeUserConnection(Integer userId, WebSocketSession session) {
    Set<WebSocketSession> sessions = userConnections.get(userId);
    if (sessions == null) {
      return false;
    }
    sessions.remove(session);
    if (sessions.isEmpty()) {
      userConnections.remove(userId);
      return true;
    }
    return false;
  }

  public Set<WebSocketSession> getUserSessions(Integer userId) {
    return userConnections.getOrDefault(userId, Set.of());
  }

  public boolean isUserOnline(Integer userId) {
    return userConnections.containsKey(userId);
  }

  public void joinRoom(Integer roomId, WebSocketSession session) {
    chatRooms
        .computeIfAbsent(roomId, k -> Collections.newSetFromMap(new ConcurrentHashMap<>()))
        .add(session);
  }

  public Set<WebSocketSession> getRoomSessions(Integer roomId) {
    return chatRooms.getOrDefault(roomId, Set.of());
  }

  public void removeFromAllRooms(WebSocketSession session) {
    for (Set<WebSocketSession> clients : chatRooms.values()) {
      clients.remove(session);
    }
  }
}
