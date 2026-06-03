package serverProgramingProject.demo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

// Native query 결과 매핑 + 클라이언트 JSON 응답 (snake_case)
public interface FriendRow {
  @JsonProperty("friend_id")
  Integer getFriendId();

  @JsonProperty("friend_name")
  String getFriendName();

  @JsonProperty("profile_image")
  String getProfileImage();
}
