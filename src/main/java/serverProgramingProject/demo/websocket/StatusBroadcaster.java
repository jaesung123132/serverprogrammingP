package serverProgramingProject.demo.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import serverProgramingProject.demo.service.FriendService;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Component
public class StatusBroadcaster {

  private final FriendService friendService;
  private final WebSocketSessionRegistry registry;
  private final ObjectMapper objectMapper;

  public StatusBroadcaster(FriendService friendService,
                           WebSocketSessionRegistry registry,
                           ObjectMapper objectMapper) {
    this.friendService = friendService;
    this.registry = registry;
    this.objectMapper = objectMapper;
  }

  // 친구들에게 본인의 온/오프라인 상태를 알린다.
  public void broadcastStatusToFriends(Integer userId, boolean online) {
    String type = online ? "friend_online" : "friend_offline";
    Map<String, Object> payload = new HashMap<>();
    payload.put("type", type);
    payload.put("userId", userId);

    String json;
    try {
      json = objectMapper.writeValueAsString(payload);
    } catch (JsonProcessingException e) {
      return;
    }

    List<Integer> friendIds = friendService.findAcceptedFriendIds(userId);
    for (Integer fid : friendIds) {
      sendToUser(fid, json);
    }
  }

  // 본인 친구들의 현재 접속 상태 맵을 본인에게 송신한다.
  public void sendFriendStatusList(Integer userId, WebSocketSession session) {
    Map<Integer, Boolean> statuses = new HashMap<>();
    for (Integer fid : friendService.findAcceptedFriendIds(userId)) {
      statuses.put(fid, registry.isUserOnline(fid));
    }
    Map<String, Object> payload = new HashMap<>();
    payload.put("type", "friend_status_list");
    payload.put("statuses", statuses);

    try {
      session.sendMessage(new TextMessage(objectMapper.writeValueAsString(payload)));
    } catch (IOException ignored) {
    }
  }

  private void sendToUser(Integer userId, String json) {
    for (WebSocketSession ws : registry.getUserSessions(userId)) {
      if (ws.isOpen()) {
        try {
          ws.sendMessage(new TextMessage(json));
        } catch (IOException ignored) {
        }
      }
    }
  }
}
