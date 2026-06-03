package serverProgramingProject.demo.common.interceptor;

import serverProgramingProject.demo.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class ProfileImageInterceptor implements HandlerInterceptor {

  private static final String DEFAULT_PROFILE = "/uploads/profile/Default_profile.png";

  private final UserRepository userRepository;

  public ProfileImageInterceptor(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  // 화면 렌더링 직전에 myProfileImg 값을 모델에 주입한다.
  @Override
  public void postHandle(HttpServletRequest request,
                         HttpServletResponse response,
                         Object handler,
                         @Nullable ModelAndView modelAndView) {
    if (modelAndView == null) {
      return;
    }
    HttpSession session = request.getSession(false);
    Object userIdAttr = session != null ? session.getAttribute("userId") : null;
    String myProfileImg = null;

    if (userIdAttr instanceof Integer userId) {
      myProfileImg = userRepository.findById(userId)
          .map(u -> u.getProfileImage() != null ? u.getProfileImage() : DEFAULT_PROFILE)
          .orElse(null);
    }

    modelAndView.addObject("myProfileImg", myProfileImg);
  }
}
