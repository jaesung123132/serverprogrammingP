package serverProgramingProject.demo.service;

import serverProgramingProject.demo.dto.LoginResult;
import serverProgramingProject.demo.dto.RegisterResult;
import serverProgramingProject.demo.entity.User;
import serverProgramingProject.demo.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  private static final String INVALID_CREDENTIAL_MSG = "아이디 또는 비밀번호가 틀립니다.";
  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

  private final UserRepository userRepository;
  private final BCryptPasswordEncoder passwordEncoder;

  public AuthService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public LoginResult login(String email, String rawPassword) {
    Optional<User> userOpt = userRepository.findByEmail(email);
    if (userOpt.isEmpty()) {
      return LoginResult.fail(INVALID_CREDENTIAL_MSG);
    }
    User user = userOpt.get();
    if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
      return LoginResult.fail(INVALID_CREDENTIAL_MSG);
    }
    return LoginResult.ok(user);
  }

  @Transactional
  public RegisterResult register(String username, String email, String rawPassword) {
    if (username == null || username.isBlank()) {
      return RegisterResult.fail("아이디를 입력해 주세요.");
    }
    if (username.length() > 20) {
      return RegisterResult.fail("아이디는 20자 이내여야 합니다.");
    }
    if (email == null || email.isBlank() || !EMAIL_PATTERN.matcher(email).matches()) {
      return RegisterResult.fail("유효한 이메일을 입력해 주세요.");
    }
    if (email.length() > 50) {
      return RegisterResult.fail("이메일은 50자 이내여야 합니다.");
    }
    if (rawPassword == null || rawPassword.length() < 4) {
      return RegisterResult.fail("비밀번호는 4자 이상이어야 합니다.");
    }
    if (userRepository.existsByUsername(username)) {
      return RegisterResult.fail("이미 사용 중인 아이디입니다.");
    }
    if (userRepository.existsByEmail(email)) {
      return RegisterResult.fail("이미 사용 중인 이메일입니다.");
    }

    User user = new User();
    user.setUsername(username);
    user.setEmail(email);
    user.setPassword(passwordEncoder.encode(rawPassword));
    user.setStatus("ACTIVE");
    user.setCreatedAt(LocalDateTime.now());

    User saved = userRepository.save(user);
    return RegisterResult.ok(saved);
  }
}
