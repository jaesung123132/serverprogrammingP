package serverProgramingProject.demo.config;

import jakarta.annotation.PostConstruct;
import java.io.File;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class StorageInitializer {

  @Value("${app.upload.profile-dir}")
  private String profileDir;

  // 부팅 시 프로필 업로드 디렉토리가 없으면 생성한다.
  @PostConstruct
  public void init() {
    File dir = new File(profileDir);
    if (!dir.exists() && !dir.mkdirs()) {
      throw new IllegalStateException("프로필 업로드 디렉토리를 생성하지 못했습니다: " + dir.getAbsolutePath());
    }
  }
}
