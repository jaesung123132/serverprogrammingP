package serverProgramingProject.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RegisterRequest {

  @JsonProperty("_id")
  private String username;

  @JsonProperty("_mail")
  private String email;

  @JsonProperty("_pwd")
  private String password;

  public String getUsername() {
    return username;
  }

  public String getEmail() {
    return email;
  }

  public String getPassword() {
    return password;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
