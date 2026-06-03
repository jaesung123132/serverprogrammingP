package serverProgramingProject.demo.controller;

import serverProgramingProject.demo.dto.LoginRequest;
import serverProgramingProject.demo.dto.LoginResult;
import serverProgramingProject.demo.entity.User;
import serverProgramingProject.demo.service.AuthService;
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
@RequestMapping("/login")
public class LoginController {

  private final AuthService authService;

  public LoginController(AuthService authService) {
    this.authService = authService;
  }

  @GetMapping
  public String loginPage() {
    return "index";
  }

  @PostMapping
  @ResponseBody
  public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req,
                                                   HttpSession session) {
    LoginResult result = authService.login(req.getId(), req.getPwd());
    Map<String, Object> body = new HashMap<>();

    if (!result.success()) {
      body.put("success", false);
      body.put("message", result.message());
      return ResponseEntity.status(401).body(body);
    }

    User user = result.user();
    session.setAttribute("userId", user.getId());
    session.setAttribute("username", user.getUsername());

    body.put("success", true);
    body.put("redirect", "/main");
    return ResponseEntity.ok(body);
  }
}
