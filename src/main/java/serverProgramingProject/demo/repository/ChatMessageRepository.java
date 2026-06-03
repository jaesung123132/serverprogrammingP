package serverProgramingProject.demo.repository;

import serverProgramingProject.demo.entity.ChatMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

  List<ChatMessage> findByRoomIdOrderByCreatedAtAsc(Integer roomId);

  // 상대방이 보낸 메시지를 읽음 처리
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Transactional
  @Query(value = """
      UPDATE chat_messages
      SET is_read = 1
      WHERE room_id = :roomId AND sender_id != :myId
      """, nativeQuery = true)
  void markOpponentMessagesAsRead(@Param("roomId") Integer roomId,
                                  @Param("myId") Integer myId);
}
