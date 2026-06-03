package serverProgramingProject.demo.controller;

import serverProgramingProject.demo.dto.ChatMessageDto;
import serverProgramingProject.demo.dto.ChatRoomResponse;
import serverProgramingProject.demo.service.ChatService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

  private final ChatService chatService;

  public ChatController(ChatService chatService) {
    this.chatService = chatService;
  }

  @PostMapping("/room")
  public ResponseEntity<?> openRoom(@RequestBody Map<String, Integer> body, HttpSession session) {
    Integer myId = (Integer) session.getAttribute("userId");
    Integer friendId = body.get("friendId");
    if (myId == null || friendId == null) {
      return ResponseEntity.badRequest().body(Map.of("message", "사용자 ID가 필요합니다."));
    }
    try {
      ChatRoomResponse res = chatService.openRoom(myId, friendId);
      return ResponseEntity.ok(res);
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("message", "서버 오류"));
    }
  }

  @GetMapping("/history/{roomId}")
  public ResponseEntity<?> history(@PathVariable("roomId") Integer roomId, HttpSession session) {
    Integer myId = (Integer) session.getAttribute("userId");
    if (myId == null) {
      return ResponseEntity.status(401).body(Map.of("message", "로그인이 필요합니다."));
    }
    try {
      List<ChatMessageDto> messages = chatService.loadHistory(roomId, myId);
      return ResponseEntity.ok(messages);
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("message", "서버 오류"));
    }
  }
}
