package serverProgramingProject.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_rooms")
public class ChatRoom {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "room_id")
  private Integer roomId;

  @Column(name = "user_one_id", nullable = false)
  private Integer userOneId;

  @Column(name = "user_two_id", nullable = false)
  private Integer userTwoId;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  public ChatRoom() {
  }

  public ChatRoom(Integer userOneId, Integer userTwoId) {
    this.userOneId = userOneId;
    this.userTwoId = userTwoId;
  }

  public Integer getRoomId() {
    return roomId;
  }

  public Integer getUserOneId() {
    return userOneId;
  }

  public Integer getUserTwoId() {
    return userTwoId;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
