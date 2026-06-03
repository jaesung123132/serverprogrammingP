package serverProgramingProject.demo.controller;

import serverProgramingProject.demo.dto.SingerIntroView;
import serverProgramingProject.demo.service.MyPageService;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/singer_intro")
public class MyPageController {

  private final MyPageService myPageService;

  public MyPageController(MyPageService myPageService) {
    this.myPageService = myPageService;
  }

  @GetMapping
  public String introPage(@RequestParam(value = "id", required = false) Integer pageUserId,
                          HttpSession session,
                          Model model) {
    Integer userId = (Integer) session.getAttribute("userId");
    if (userId == null) {
      return "redirect:/login";
    }

    Integer targetUserId = pageUserId != null ? pageUserId : userId;
    SingerIntroView view = myPageService.buildIntroView(userId, targetUserId);

    model.addAttribute("profileName", view.profileName());
    model.addAttribute("profileImage", view.profileImage());
    model.addAttribute("playlists", view.playlists());
    model.addAttribute("isMe", view.isMe());
    model.addAttribute("relationStatus", view.relationStatus());
    model.addAttribute("targetUserId", view.targetUserId());

    return "singer_intro";
  }

  @PostMapping("/profile/upload")
  @ResponseBody
  public ResponseEntity<Map<String, Object>> uploadProfile(
      @RequestParam("profile") MultipartFile profile,
      HttpSession session) {
    Map<String, Object> body = new HashMap<>();
    Integer userId = (Integer) session.getAttribute("userId");
    if (userId == null) {
      body.put("success", false);
      body.put("message", "로그인 필요");
      return ResponseEntity.status(401).body(body);
    }

    try {
      String webPath = myPageService.uploadProfileImage(userId, profile);
      body.put("success", true);
      body.put("image", webPath);
      return ResponseEntity.ok(body);
    } catch (IllegalArgumentException e) {
      body.put("success", false);
      body.put("message", e.getMessage());
      return ResponseEntity.badRequest().body(body);
    } catch (Exception e) {
      body.put("success", false);
      body.put("message", "업로드 실패");
      return ResponseEntity.status(500).body(body);
    }
  }
}
