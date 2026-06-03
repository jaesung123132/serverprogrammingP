package serverProgramingProject.demo.service;

import serverProgramingProject.demo.dto.PlaylistRow;
import serverProgramingProject.demo.dto.UploadRequest;
import serverProgramingProject.demo.entity.Emotion;
import serverProgramingProject.demo.entity.PlaylistEmotion;
import serverProgramingProject.demo.entity.UserPlaylist;
import serverProgramingProject.demo.repository.EmotionRepository;
import serverProgramingProject.demo.repository.PlaylistEmotionRepository;
import serverProgramingProject.demo.repository.UserPlaylistRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlaylistService {

  // /api/playlists/:emotion 에서 허용되는 감정 키 (소문자)
  private static final Set<String> ALLOWED_EMOTIONS = Set.of(
      "happy", "sad", "calm", "excited",
      "epic", "nostalgic",
      "drive", "party", "focus", "romance"
  );

  private final UserPlaylistRepository playlistRepository;
  private final EmotionRepository emotionRepository;
  private final PlaylistEmotionRepository playlistEmotionRepository;

  public PlaylistService(UserPlaylistRepository playlistRepository,
                         EmotionRepository emotionRepository,
                         PlaylistEmotionRepository playlistEmotionRepository) {
    this.playlistRepository = playlistRepository;
    this.emotionRepository = emotionRepository;
    this.playlistEmotionRepository = playlistEmotionRepository;
  }

  public List<PlaylistRow> findAll() {
    return playlistRepository.findAllAvailable();
  }

  // /api/playlists/search/title (LIMIT 50)
  public List<PlaylistRow> searchByTitleLimited(String keyword) {
    return playlistRepository.searchByTitleLimited("%" + keyword + "%");
  }

  // /api/search (헤더 검색, created_at DESC)
  public List<PlaylistRow> headerSearch(String keyword) {
    return playlistRepository.searchByTitleOrderByCreatedAtDesc("%" + keyword + "%");
  }

  public boolean isAllowedEmotion(String emotion) {
    return emotion != null && ALLOWED_EMOTIONS.contains(emotion);
  }

  // 첫 글자만 대문자로 변환 (DB 의 emotion_key 형식과 일치)
  public List<PlaylistRow> findByEmotion(String emotion) {
    String key = emotion.substring(0, 1).toUpperCase() + emotion.substring(1);
    return playlistRepository.findByEmotionKey(key);
  }

  @Transactional
  public void register(UploadRequest req, Integer userId) {
    UserPlaylist saved = playlistRepository.save(
        new UserPlaylist(req.getTitle(), req.getUrl(), userId, "AVAILABLE")
    );

    Optional<Emotion> emoOpt = emotionRepository.findByEmotionKey(req.getEmotion());
    if (emoOpt.isPresent()) {
      playlistEmotionRepository.save(
          new PlaylistEmotion(saved.getPlaylistId(), emoOpt.get().getEmotionId())
      );
    }
  }
}
