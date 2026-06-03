package serverProgramingProject.demo.controller;

import serverProgramingProject.demo.dto.PlaylistRow;
import serverProgramingProject.demo.dto.RegisterRequest;
import serverProgramingProject.demo.dto.RegisterResult;
import serverProgramingProject.demo.service.AuthService;
import serverProgramingProject.demo.service.PlaylistService;
import jakarta.servlet.http.HttpSession;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {

  private final PlaylistService playlistService;
  private final AuthService authService;

  public AuthController(PlaylistService playlistService, AuthService authService) {
    this.playlistService = playlistService;
    this.authService = authService;
  }

  @GetMapping("/me")
  public Map<String, Object> me(HttpSession session) {
    Map<String, Object> body = new HashMap<>();
    Object userId = session.getAttribute("userId");
    if (userId == null) {
      body.put("isLoggedIn", false);
      return body;
    }
    body.put("isLoggedIn", true);
    body.put("userId", userId);
    body.put("username", session.getAttribute("username"));
    return body;
  }

  @PostMapping("/logout")
  public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
    Map<String, Object> body = new HashMap<>();
    try {
      session.invalidate();
      body.put("success", true);
      return ResponseEntity.ok(body);
    } catch (Exception e) {
      body.put("success", false);
      body.put("message", "로그아웃 실패");
      return ResponseEntity.status(500).body(body);
    }
  }

  @PostMapping("/register")
  public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest req) {
    RegisterResult result = authService.register(req.getUsername(), req.getEmail(), req.getPassword());
    Map<String, Object> body = new HashMap<>();

    if (!result.success()) {
      body.put("success", false);
      body.put("message", result.message());
      return ResponseEntity.status(400).body(body);
    }

    body.put("success", true);
    body.put("message", "회원가입이 완료되었습니다.");
    body.put("userId", result.user().getId());
    return ResponseEntity.ok(body);
  }

  // 헤더 검색 (created_at DESC)
  @GetMapping("/search")
  public List<PlaylistRow> search(@RequestParam(value = "q", required = false) String q) {
    if (q == null || q.isBlank()) {
      return Collections.emptyList();
    }
    return playlistService.headerSearch(q);
  }
}
