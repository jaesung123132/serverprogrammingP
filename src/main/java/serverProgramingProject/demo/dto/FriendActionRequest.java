package serverProgramingProject.demo.dto;

public class FriendActionRequest {

  private Integer targetId;
  private String action;

  public Integer getTargetId() {
    return targetId;
  }

  public String getAction() {
    return action;
  }

  public void setTargetId(Integer targetId) {
    this.targetId = targetId;
  }

  public void setAction(String action) {
    this.action = action;
  }
}
