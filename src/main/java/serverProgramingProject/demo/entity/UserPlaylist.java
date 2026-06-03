package serverProgramingProject.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_playlists")
public class UserPlaylist {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "playlist_id")
  private Integer playlistId;

  @Column(nullable = false, length = 255)
  private String title;

  @Column(name = "youtube_url", nullable = false, length = 255)
  private String youtubeUrl;

  @Column(name = "user_id", nullable = false)
  private Integer userId;

  // AVAILABLE / DELETED / PENDING
  @Column(nullable = false, length = 20)
  private String status;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  public UserPlaylist() {
  }

  public UserPlaylist(String title, String youtubeUrl, Integer userId, String status) {
    this.title = title;
    this.youtubeUrl = youtubeUrl;
    this.userId = userId;
    this.status = status;
  }

  public Integer getPlaylistId() {
    return playlistId;
  }

  public String getTitle() {
    return title;
  }

  public String getYoutubeUrl() {
    return youtubeUrl;
  }

  public Integer getUserId() {
    return userId;
  }

  public String getStatus() {
    return status;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
