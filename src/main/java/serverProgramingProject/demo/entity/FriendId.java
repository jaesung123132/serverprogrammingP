package serverProgramingProject.demo.entity;

import java.io.Serializable;
import java.util.Objects;

public class FriendId implements Serializable {

  private Integer userOneId;
  private Integer userTwoId;

  public FriendId() {
  }

  public FriendId(Integer userOneId, Integer userTwoId) {
    this.userOneId = userOneId;
    this.userTwoId = userTwoId;
  }

  public Integer getUserOneId() {
    return userOneId;
  }

  public Integer getUserTwoId() {
    return userTwoId;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof FriendId that)) return false;
    return Objects.equals(userOneId, that.userOneId)
        && Objects.equals(userTwoId, that.userTwoId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(userOneId, userTwoId);
  }
}
