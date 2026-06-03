package serverProgramingProject.demo.repository;

import serverProgramingProject.demo.entity.ChatRoom;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Integer> {

  // 정렬된 (작은 ID, 큰 ID) 쌍으로 채팅방 조회
  Optional<ChatRoom> findByUserOneIdAndUserTwoId(Integer userOneId, Integer userTwoId);
}
