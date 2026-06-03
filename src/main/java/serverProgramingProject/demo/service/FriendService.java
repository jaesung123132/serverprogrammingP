package serverProgramingProject.demo.service;

import serverProgramingProject.demo.dto.FriendListResponse;
import serverProgramingProject.demo.repository.FriendRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FriendService {

  private final FriendRepository friendRepository;

  public FriendService(FriendRepository friendRepository) {
    this.friendRepository = friendRepository;
  }

  public FriendListResponse listFriendsAndRequests(Integer myId) {
    return new FriendListResponse(
        friendRepository.findAcceptedFriends(myId),
        friendRepository.findPendingRequests(myId)
    );
  }

  // request / accept / delete 분기
  public String handleAction(Integer myId, Integer targetId, String action) {
    int u1 = Math.min(myId, targetId);
    int u2 = Math.max(myId, targetId);

    return switch (action) {
      case "request" -> {
        friendRepository.insertRequest(u1, u2, myId);
        yield "친구 신청을 보냈습니다.";
      }
      case "accept" -> {
        friendRepository.acceptRequest(u1, u2, myId);
        yield "친구 신청을 수락했습니다.";
      }
      case "delete" -> {
        friendRepository.deleteByPair(u1, u2);
        yield "삭제되었습니다.";
      }
      default -> null;
    };
  }

  public List<Integer> findAcceptedFriendIds(Integer myId) {
    return friendRepository.findAcceptedFriendIds(myId);
  }
}
