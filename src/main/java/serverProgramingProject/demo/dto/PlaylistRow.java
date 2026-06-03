package serverProgramingProject.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

// Native query 결과 매핑 + 클라이언트 JSON 응답 (snake_case)
public interface PlaylistRow {
  @JsonProperty("playlist_id")
  Integer getPlaylistId();

  String getTitle();

  @JsonProperty("youtube_url")
  String getYoutubeUrl();

  @JsonProperty("user_id")
  Integer getUserId();

  String getUsername();
}
