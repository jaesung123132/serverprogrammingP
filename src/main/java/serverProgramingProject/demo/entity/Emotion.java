package serverProgramingProject.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "emotions")
public class Emotion {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "emotion_id")
  private Integer emotionId;

  @Column(name = "emotion_key", nullable = false, unique = true, length = 50)
  private String emotionKey;

  public Integer getEmotionId() {
    return emotionId;
  }

  public String getEmotionKey() {
    return emotionKey;
  }
}
