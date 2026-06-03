package serverProgramingProject.demo.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

  // 세션 가드 후 메인 페이지 렌더
  @GetMapping("/main")
  public String mainPage(HttpSession session) {
    if (session.getAttribute("userId") == null) {
      return "redirect:/login";
    }
    return "main";
  }

  @GetMapping("/chat")
  public String chatPage() {
    return "chat";
  }
}
