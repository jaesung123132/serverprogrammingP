package serverProgramingProject.demo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import serverProgramingProject.demo.entity.ChatMessage;
import java.time.LocalDateTime;

// 클라이언트가 기대하는 snake_case 키로 직렬화
public record ChatMessageDto(
    @JsonProperty("message_id") Long messageId,
    @JsonProperty("room_id") Integer roomId,
    @JsonProperty("sender_id") Integer senderId,
    @JsonProperty("content") String content,
    @JsonProperty("created_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING) LocalDateTime createdAt,
    @JsonProperty("is_read") Boolean isRead) {

  public static ChatMessageDto from(ChatMessage m) {
    return new ChatMessageDto(
        m.getMessageId(),
        m.getRoomId(),
        m.getSenderId(),
        m.getContent(),
        m.getCreatedAt(),
        m.getIsRead());
  }
}
