package serverProgramingProject.demo.repository;

import serverProgramingProject.demo.entity.Emotion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmotionRepository extends JpaRepository<Emotion, Integer> {

  Optional<Emotion> findByEmotionKey(String emotionKey);
}
