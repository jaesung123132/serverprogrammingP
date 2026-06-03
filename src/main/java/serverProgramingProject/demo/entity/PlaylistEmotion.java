package serverProgramingProject.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "playlist_emotions")
@IdClass(PlaylistEmotionId.class)
public class PlaylistEmotion {

  @Id
  @Column(name = "playlist_id")
  private Integer playlistId;

  @Id
  @Column(name = "emotion_id")
  private Integer emotionId;

  public PlaylistEmotion() {
  }

  public PlaylistEmotion(Integer playlistId, Integer emotionId) {
    this.playlistId = playlistId;
    this.emotionId = emotionId;
  }

  public Integer getPlaylistId() {
    return playlistId;
  }

  public Integer getEmotionId() {
    return emotionId;
  }
}
