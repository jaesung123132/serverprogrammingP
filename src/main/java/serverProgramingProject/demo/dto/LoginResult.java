package serverProgramingProject.demo.dto;

import serverProgramingProject.demo.entity.User;

// 인증 성공 시 사용자 정보를 함께 전달하기 위한 결과 객체
public record LoginResult(boolean success, String message, User user) {

  public static LoginResult fail(String message) {
    return new LoginResult(false, message, null);
  }

  public static LoginResult ok(User user) {
    return new LoginResult(true, null, user);
  }
}
