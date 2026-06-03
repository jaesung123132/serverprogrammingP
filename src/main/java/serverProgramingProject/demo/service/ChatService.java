package serverProgramingProject.demo.service;

import serverProgramingProject.demo.dto.ChatMessageDto;
import serverProgramingProject.demo.dto.ChatRoomResponse;
import serverProgramingProject.demo.entity.ChatMessage;
import serverProgramingProject.demo.entity.ChatRoom;
import serverProgramingProject.demo.entity.User;
import serverProgramingProject.demo.repository.ChatMessageRepository;
import serverProgramingProject.demo.repository.ChatRoomRepository;
import serverProgramingProject.demo.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

  private final ChatRoomRepository chatRoomRepository;
  private final ChatMessageRepository chatMessageRepository;
  private final UserRepository userRepository;

  public ChatService(ChatRoomRepository chatRoomRepository,
                     ChatMessageRepository chatMessageRepository,
                     UserRepository userRepository) {
    this.chatRoomRepository = chatRoomRepository;
    this.chatMessageRepository = chatMessageRepository;
    this.userRepository = userRepository;
  }

  // 정렬된 (작은ID, 큰ID) 쌍으로 방을 조회하고 없으면 생성
  @Transactional
  public ChatRoomResponse openRoom(Integer myId, Integer friendId) {
    int u1 = Math.min(myId, friendId);
    int u2 = Math.max(myId, friendId);

    ChatRoom room = chatRoomRepository
        .findByUserOneIdAndUserTwoId(u1, u2)
        .orElseGet(() -> chatRoomRepository.save(new ChatRoom(u1, u2)));

    String friendName = userRepository.findById(friendId)
        .map(User::getUsername)
        .orElse("알 수 없음");

    return new ChatRoomResponse(room.getRoomId(), friendName);
  }

  // 메시지 기록 + 상대방 메시지 읽음 처리
  @Transactional
  public List<ChatMessageDto> loadHistory(Integer roomId, Integer myId) {
    chatMessageRepository.markOpponentMessagesAsRead(roomId, myId);
    return chatMessageRepository.findByRoomIdOrderByCreatedAtAsc(roomId)
        .stream()
        .map(ChatMessageDto::from)
        .toList();
  }

  // WebSocket 에서 호출: 메시지 저장 후 ID 와 시간을 포함한 DTO 반환
  @Transactional
  public ChatMessageDto saveIncomingMessage(Integer roomId, Integer senderId, String content) {
    ChatMessage saved = chatMessageRepository.save(new ChatMessage(roomId, senderId, content));
    Optional<ChatMessage> reloaded = chatMessageRepository.findById(saved.getMessageId());
    return ChatMessageDto.from(reloaded.orElse(saved));
  }
}
