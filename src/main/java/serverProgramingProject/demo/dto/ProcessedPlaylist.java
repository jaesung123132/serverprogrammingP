package serverProgramingProject.demo.dto;

import java.time.LocalDateTime;

// singer_intro 화면용 가공된 플레이리스트 표현
public record ProcessedPlaylist(
    Integer playlistId,
    String title,
    String youtubeUrl,
    LocalDateTime createdAt,
    String videoId,
    String listId) {
}
