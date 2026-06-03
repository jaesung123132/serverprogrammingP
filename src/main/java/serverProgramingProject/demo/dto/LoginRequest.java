package serverProgramingProject.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

// 기존 Node 코드의 _id, _pwd 필드명을 그대로 받기 위한 DTO
public class LoginRequest {

  @JsonProperty("_id")
  private String id;

  @JsonProperty("_pwd")
  private String pwd;

  public String getId() {
    return id;
  }

  public String getPwd() {
    return pwd;
  }

  public void setId(String id) {
    this.id = id;
  }

  public void setPwd(String pwd) {
    this.pwd = pwd;
  }
}
