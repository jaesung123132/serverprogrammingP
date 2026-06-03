package serverProgramingProject.demo.dto;

import serverProgramingProject.demo.entity.User;

public record RegisterResult(boolean success, String message, User user) {

  public static RegisterResult fail(String message) {
    return new RegisterResult(false, message, null);
  }

  public static RegisterResult ok(User user) {
    return new RegisterResult(true, null, user);
  }
}
