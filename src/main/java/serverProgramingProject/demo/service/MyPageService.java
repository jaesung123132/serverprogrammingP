package serverProgramingProject.demo.service;

import serverProgramingProject.demo.common.util.YoutubeUrlParser;
import serverProgramingProject.demo.common.util.YoutubeUrlParser.ParsedYoutubeUrl;
import serverProgramingProject.demo.dto.ProcessedPlaylist;
import serverProgramingProject.demo.dto.SingerIntroView;
import serverProgramingProject.demo.entity.Friend;
import serverProgramingProject.demo.entity.User;
import serverProgramingProject.demo.entity.UserPlaylist;
import serverProgramingProject.demo.repository.FriendRepository;
import serverProgramingProject.demo.repository.UserPlaylistRepository;
import serverProgramingProject.demo.repository.UserRepository;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MyPageService {

  private static final String DEFAULT_PROFILE = "/uploads/profile/Default_profile.png";

  private final UserRepository userRepository;
  private final UserPlaylistRepository userPlaylistRepository;
  private final FriendRepository friendRepository;

  @Value("${app.upload.profile-dir}")
  private String profileDir;

  public MyPageService(UserRepository userRepository,
                       UserPlaylistRepository userPlaylistRepository,
                       FriendRepository friendRepository) {
    this.userRepository = userRepository;
    this.userPlaylistRepository = userPlaylistRepository;
    this.friendRepository = friendRepository;
  }

  // singer_intro 화면용 모델 구성
  public SingerIntroView buildIntroView(Integer myId, Integer pageUserId) {
    Optional<User> userOpt = userRepository.findById(pageUserId);
    String profileName = userOpt.map(User::getUsername).orElse("알 수 없음");
    String profileImage = userOpt
        .map(u -> u.getProfileImage() != null ? u.getProfileImage() : DEFAULT_PROFILE)
        .orElse(DEFAULT_PROFILE);

    List<UserPlaylist> playlists = userPlaylistRepository
        .findByUserIdOrderByCreatedAtDesc(pageUserId);

    List<ProcessedPlaylist> processed = playlists.stream()
        .map(p -> {
          ParsedYoutubeUrl parsed = YoutubeUrlParser.parse(p.getYoutubeUrl());
          return new ProcessedPlaylist(
              p.getPlaylistId(),
              p.getTitle(),
              p.getYoutubeUrl(),
              p.getCreatedAt(),
              parsed.videoId(),
              parsed.listId());
        })
        .toList();

    boolean isMe = Objects.equals(myId, pageUserId);
    String relationStatus = analyzeRelation(myId, pageUserId, isMe);

    return new SingerIntroView(
        profileName, profileImage, processed, isMe, relationStatus, pageUserId
    );
  }

  // NONE / FRIEND / PENDING_SENT / PENDING_RECEIVED
  private String analyzeRelation(Integer myId, Integer pageUserId, boolean isMe) {
    if (isMe) {
      return "NONE";
    }
    Optional<Friend> relation = friendRepository.findRelationBetween(myId, pageUserId);
    if (relation.isEmpty()) {
      return "NONE";
    }
    Friend r = relation.get();
    if ("ACCEPTED".equals(r.getStatus())) {
      return "FRIEND";
    }
    if ("PENDING".equals(r.getStatus())) {
      return Objects.equals(r.getActionUserId(), myId) ? "PENDING_SENT" : "PENDING_RECEIVED";
    }
    return "NONE";
  }

  // 프로필 이미지 업로드 처리. 저장 후 DB 의 profile_image 갱신, 외부 URL 경로 반환
  @Transactional
  public String uploadProfileImage(Integer userId, MultipartFile file) throws IOException {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("파일이 없습니다.");
    }

    String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "";
    String ext = "";
    int dot = original.lastIndexOf('.');
    if (dot >= 0) {
      ext = original.substring(dot);
    }

    String filename = "profile_" + userId + "_" + System.currentTimeMillis() + ext;

    File dir = new File(profileDir);
    if (!dir.exists() && !dir.mkdirs()) {
      throw new IOException("업로드 디렉토리 생성 실패: " + dir.getAbsolutePath());
    }
    File dest = new File(dir, filename);
    file.transferTo(dest);

    String webPath = "/uploads/profile/" + filename;
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new IllegalStateException("사용자를 찾을 수 없습니다."));
    user.setProfileImage(webPath);
    userRepository.save(user);
    return webPath;
  }
}
