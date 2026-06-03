package serverProgramingProject.demo.controller;

import serverProgramingProject.demo.dto.UploadRequest;
import serverProgramingProject.demo.service.PlaylistService;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/upload")
public class UploadController {

  private final PlaylistService playlistService;

  public UploadController(PlaylistService playlistService) {
    this.playlistService = playlistService;
  }

  @GetMapping
  public String uploadPage(HttpSession session) {
    if (session.getAttribute("userId") == null) {
      return "redirect:/login";
    }
    return "upload";
  }

  @PostMapping
  @ResponseBody
  public ResponseEntity<Map<String, Object>> upload(@RequestBody UploadRequest req,
                                                    HttpSession session) {
    Map<String, Object> body = new HashMap<>();
    Integer userId = (Integer) session.getAttribute("userId");

    if (userId == null) {
      body.put("success", false);
      body.put("message", "로그인 필요");
      return ResponseEntity.ok(body);
    }
    if (isBlank(req.getTitle()) || isBlank(req.getUrl()) || isBlank(req.getEmotion())) {
      body.put("success", false);
      body.put("message", "모든 항목 입력 필요");
      return ResponseEntity.ok(body);
    }

    try {
      playlistService.register(req, userId);
      body.put("success", true);
      return ResponseEntity.ok(body);
    } catch (Exception e) {
      body.put("success", false);
      body.put("message", "서버 오류");
      return ResponseEntity.ok(body);
    }
  }

  private boolean isBlank(String s) {
    return s == null || s.isBlank();
  }
}
