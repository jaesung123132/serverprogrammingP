package serverProgramingProject.demo.dto;

import java.util.List;

// singer_intro.html 에 전달되는 모델 묶음
public record SingerIntroView(
    String profileName,
    String profileImage,
    List<ProcessedPlaylist> playlists,
    boolean isMe,
    String relationStatus,
    Integer targetUserId) {
}
