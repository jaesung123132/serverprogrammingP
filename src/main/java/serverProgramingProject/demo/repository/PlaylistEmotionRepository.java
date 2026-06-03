package serverProgramingProject.demo.repository;

import serverProgramingProject.demo.entity.PlaylistEmotion;
import serverProgramingProject.demo.entity.PlaylistEmotionId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistEmotionRepository
    extends JpaRepository<PlaylistEmotion, PlaylistEmotionId> {
}
