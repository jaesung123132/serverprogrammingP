package serverProgramingProject.demo.controller;

import serverProgramingProject.demo.dto.PlaylistRow;
import serverProgramingProject.demo.service.PlaylistService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

  private final PlaylistService playlistService;

  public PlaylistController(PlaylistService playlistService) {
    this.playlistService = playlistService;
  }

  @GetMapping
  public List<PlaylistRow> listAll() {
    return playlistService.findAll();
  }

  // 제목 검색 API
  @GetMapping("/search/title")
  public ResponseEntity<?> searchByTitle(@RequestParam(value = "q", required = false) String q) {
    if (q == null || q.isBlank()) {
      return ResponseEntity.badRequest().body(Map.of("message", "검색어가 필요합니다."));
    }
    return ResponseEntity.ok(playlistService.searchByTitleLimited(q));
  }

  // 감정별 플레이리스트
  @GetMapping("/{emotion}")
  public ResponseEntity<?> byEmotion(@PathVariable("emotion") String emotion) {
    if (!playlistService.isAllowedEmotion(emotion)) {
      return ResponseEntity.badRequest().body(Map.of("message", "잘못된 감정 유형입니다."));
    }
    try {
      return ResponseEntity.ok(playlistService.findByEmotion(emotion));
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("message", "서버 오류"));
    }
  }
}
