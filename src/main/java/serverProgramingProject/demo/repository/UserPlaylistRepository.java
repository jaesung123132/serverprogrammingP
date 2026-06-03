package serverProgramingProject.demo.repository;

import serverProgramingProject.demo.dto.PlaylistRow;
import serverProgramingProject.demo.entity.UserPlaylist;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserPlaylistRepository extends JpaRepository<UserPlaylist, Integer> {

  // 전체 가용 플레이리스트
  @Query(value = """
      SELECT
        p.playlist_id AS playlistId,
        p.title       AS title,
        p.youtube_url AS youtubeUrl,
        p.user_id     AS userId,
        u.username    AS username
      FROM user_playlists p
      JOIN users u ON p.user_id = u.id
      WHERE p.status = 'AVAILABLE'
      """, nativeQuery = true)
  List<PlaylistRow> findAllAvailable();

  // 제목 부분일치 검색 (LIMIT 50)
  @Query(value = """
      SELECT
        p.playlist_id AS playlistId,
        p.title       AS title,
        p.youtube_url AS youtubeUrl,
        p.user_id     AS userId,
        u.username    AS username
      FROM user_playlists p
      JOIN users u ON p.user_id = u.id
      WHERE p.title LIKE :keyword
        AND p.status = 'AVAILABLE'
      LIMIT 50
      """, nativeQuery = true)
  List<PlaylistRow> searchByTitleLimited(@Param("keyword") String keyword);

  // 헤더 검색 (created_at DESC)
  @Query(value = """
      SELECT
        p.playlist_id AS playlistId,
        p.title       AS title,
        p.youtube_url AS youtubeUrl,
        p.user_id     AS userId,
        u.username    AS username
      FROM user_playlists p
      JOIN users u ON p.user_id = u.id
      WHERE p.title LIKE :keyword
        AND p.status = 'AVAILABLE'
      ORDER BY p.created_at DESC
      """, nativeQuery = true)
  List<PlaylistRow> searchByTitleOrderByCreatedAtDesc(@Param("keyword") String keyword);

  // 감정별 랜덤 20건
  @Query(value = """
      SELECT
        p.playlist_id AS playlistId,
        p.title       AS title,
        p.youtube_url AS youtubeUrl,
        p.user_id     AS userId,
        u.username    AS username
      FROM user_playlists p
      JOIN playlist_emotions pe ON p.playlist_id = pe.playlist_id
      JOIN emotions e ON pe.emotion_id = e.emotion_id
      JOIN users u ON p.user_id = u.id
      WHERE e.emotion_key = :emotionKey
        AND p.status = 'AVAILABLE'
      ORDER BY RAND() LIMIT 20
      """, nativeQuery = true)
  List<PlaylistRow> findByEmotionKey(@Param("emotionKey") String emotionKey);

  // 특정 유저의 플레이리스트
  List<UserPlaylist> findByUserIdOrderByCreatedAtDesc(Integer userId);
}
