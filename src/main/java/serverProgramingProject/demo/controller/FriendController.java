package serverProgramingProject.demo.controller;

import serverProgramingProject.demo.dto.FriendActionRequest;
import serverProgramingProject.demo.dto.FriendListResponse;
import serverProgramingProject.demo.service.FriendService;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

  private final FriendService friendService;

  public FriendController(FriendService friendService) {
    this.friendService = friendService;
  }

  @GetMapping
  public ResponseEntity<?> listFriends(HttpSession session) {
    Integer myId = (Integer) session.getAttribute("userId");
    if (myId == null) {
      return ResponseEntity.status(401).body(Map.of("message", "로그인 필요"));
    }
    FriendListResponse data = friendService.listFriendsAndRequests(myId);
    return ResponseEntity.ok(data);
  }

  @PostMapping("/action")
  public ResponseEntity<Map<String, Object>> action(@RequestBody FriendActionRequest req,
                                                    HttpSession session) {
    Map<String, Object> body = new HashMap<>();
    Integer myId = (Integer) session.getAttribute("userId");

    if (myId == null) {
      body.put("success", false);
      body.put("message", "로그인 필요");
      return ResponseEntity.status(401).body(body);
    }

    Integer targetId = req.getTargetId();
    if (targetId == null) {
      body.put("success", false);
      body.put("message", "잘못된 요청");
      return ResponseEntity.badRequest().body(body);
    }

    if (myId.equals(targetId)) {
      body.put("success", false);
      body.put("message", "본인 불가");
      return ResponseEntity.badRequest().body(body);
    }

    try {
      String message = friendService.handleAction(myId, targetId, req.getAction());
      if (message == null) {
        body.put("success", false);
        body.put("message", "잘못된 요청");
        return ResponseEntity.badRequest().body(body);
      }
      body.put("success", true);
      body.put("message", message);
      return ResponseEntity.ok(body);
    } catch (Exception e) {
      body.put("success", false);
      body.put("message", "오류 발생");
      return ResponseEntity.status(500).body(body);
    }
  }
}
