package serverProgramingProject.demo.config;

import serverProgramingProject.demo.common.interceptor.ProfileImageInterceptor;
import java.io.File;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

  private final ProfileImageInterceptor profileImageInterceptor;

  @Value("${app.upload.profile-dir}")
  private String profileDir;

  public WebMvcConfig(ProfileImageInterceptor profileImageInterceptor) {
    this.profileImageInterceptor = profileImageInterceptor;
  }

  // 업로드된 프로필 이미지를 외부 디렉토리에서 직접 서빙한다.
  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    String absolute = new File(profileDir).getAbsolutePath();
    if (!absolute.endsWith(File.separator)) {
      absolute = absolute + File.separator;
    }
    registry.addResourceHandler("/uploads/profile/**")
        .addResourceLocations("file:" + absolute);
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(profileImageInterceptor)
        .addPathPatterns("/**")
        .excludePathPatterns(
            "/css/**", "/js/**", "/Object/**", "/uploads/**", "/favicon.ico", "/ws/**"
        );
  }
}
