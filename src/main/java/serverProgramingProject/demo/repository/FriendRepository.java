package serverProgramingProject.demo.repository;

import serverProgramingProject.demo.dto.FriendRow;
import serverProgramingProject.demo.entity.Friend;
import serverProgramingProject.demo.entity.FriendId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface FriendRepository extends JpaRepository<Friend, FriendId> {

  // 친구 목록 (ACCEPTED)
  @Query(value = """
      SELECT
        u.id            AS friendId,
        u.username      AS friendName,
        u.profile_image AS profileImage
      FROM friends f
      JOIN users u ON u.id = IF(f.user_one_id = :myId, f.user_two_id, f.user_one_id)
      WHERE (f.user_one_id = :myId OR f.user_two_id = :myId)
        AND f.status = 'ACCEPTED'
      """, nativeQuery = true)
  List<FriendRow> findAcceptedFriends(@Param("myId") Integer myId);

  // 받은 친구 신청 (PENDING & 내가 보낸 것 제외)
  @Query(value = """
      SELECT
        u.id            AS friendId,
        u.username      AS friendName,
        u.profile_image AS profileImage
      FROM friends f
      JOIN users u ON u.id = IF(f.user_one_id = :myId, f.user_two_id, f.user_one_id)
      WHERE (f.user_one_id = :myId OR f.user_two_id = :myId)
        AND f.status = 'PENDING'
        AND f.action_user_id != :myId
      """, nativeQuery = true)
  List<FriendRow> findPendingRequests(@Param("myId") Integer myId);

  // 두 사용자 사이 관계 (정렬 무관 양방향 검색)
  @Query(value = """
      SELECT * FROM friends
      WHERE (user_one_id = :a AND user_two_id = :b)
         OR (user_one_id = :b AND user_two_id = :a)
      LIMIT 1
      """, nativeQuery = true)
  Optional<Friend> findRelationBetween(@Param("a") Integer a, @Param("b") Integer b);

  // ACCEPTED 친구 ID 목록 (WebSocket 상태 브로드캐스트용)
  @Query(value = """
      SELECT IF(user_one_id = :myId, user_two_id, user_one_id)
      FROM friends
      WHERE (user_one_id = :myId OR user_two_id = :myId)
        AND status = 'ACCEPTED'
      """, nativeQuery = true)
  List<Integer> findAcceptedFriendIds(@Param("myId") Integer myId);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Transactional
  @Query(value = """
      INSERT INTO friends (user_one_id, user_two_id, status, action_user_id)
      VALUES (:userOneId, :userTwoId, 'PENDING', :actionUserId)
      """, nativeQuery = true)
  void insertRequest(@Param("userOneId") Integer userOneId,
                     @Param("userTwoId") Integer userTwoId,
                     @Param("actionUserId") Integer actionUserId);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Transactional
  @Query(value = """
      UPDATE friends
      SET status = 'ACCEPTED', action_user_id = :actionUserId
      WHERE user_one_id = :userOneId AND user_two_id = :userTwoId
      """, nativeQuery = true)
  void acceptRequest(@Param("userOneId") Integer userOneId,
                     @Param("userTwoId") Integer userTwoId,
                     @Param("actionUserId") Integer actionUserId);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Transactional
  @Query(value = """
      DELETE FROM friends
      WHERE user_one_id = :userOneId AND user_two_id = :userTwoId
      """, nativeQuery = true)
  void deleteByPair(@Param("userOneId") Integer userOneId,
                    @Param("userTwoId") Integer userTwoId);
}
