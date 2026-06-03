package serverProgramingProject.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "friends")
@IdClass(FriendId.class)
public class Friend {

  @Id
  @Column(name = "user_one_id")
  private Integer userOneId;

  @Id
  @Column(name = "user_two_id")
  private Integer userTwoId;

  // PENDING / ACCEPTED / BLOCKED
  @Column(nullable = false, length = 20)
  private String status;

  @Column(name = "action_user_id", nullable = false)
  private Integer actionUserId;

  public Friend() {
  }

  public Friend(Integer userOneId, Integer userTwoId, String status, Integer actionUserId) {
    this.userOneId = userOneId;
    this.userTwoId = userTwoId;
    this.status = status;
    this.actionUserId = actionUserId;
  }

  public Integer getUserOneId() {
    return userOneId;
  }

  public Integer getUserTwoId() {
    return userTwoId;
  }

  public String getStatus() {
    return status;
  }

  public Integer getActionUserId() {
    return actionUserId;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public void setActionUserId(Integer actionUserId) {
    this.actionUserId = actionUserId;
  }
}
