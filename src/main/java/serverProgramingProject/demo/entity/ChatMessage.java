package serverProgramingProject.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "message_id")
  private Long messageId;

  @Column(name = "room_id", nullable = false)
  private Integer roomId;

  @Column(name = "sender_id", nullable = false)
  private Integer senderId;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String content;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "is_read")
  private Boolean isRead;

  public ChatMessage() {
  }

  public ChatMessage(Integer roomId, Integer senderId, String content) {
    this.roomId = roomId;
    this.senderId = senderId;
    this.content = content;
    this.isRead = false;
  }

  public Long getMessageId() {
    return messageId;
  }

  public Integer getRoomId() {
    return roomId;
  }

  public Integer getSenderId() {
    return senderId;
  }

  public String getContent() {
    return content;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public Boolean getIsRead() {
    return isRead;
  }
}
