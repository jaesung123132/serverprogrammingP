package serverProgramingProject.demo.entity;

import java.io.Serializable;
import java.util.Objects;

public class PlaylistEmotionId implements Serializable {

  private Integer playlistId;
  private Integer emotionId;

  public PlaylistEmotionId() {
  }

  public PlaylistEmotionId(Integer playlistId, Integer emotionId) {
    this.playlistId = playlistId;
    this.emotionId = emotionId;
  }

  public Integer getPlaylistId() {
    return playlistId;
  }

  public Integer getEmotionId() {
    return emotionId;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof PlaylistEmotionId that)) return false;
    return Objects.equals(playlistId, that.playlistId)
        && Objects.equals(emotionId, that.emotionId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(playlistId, emotionId);
  }
}
