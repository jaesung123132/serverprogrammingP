package serverProgramingProject.demo.config;

import serverProgramingProject.demo.websocket.AuthHandshakeInterceptor;
import serverProgramingProject.demo.websocket.ChatWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.support.HttpSessionHandshakeInterceptor;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

  private final ChatWebSocketHandler chatWebSocketHandler;
  private final AuthHandshakeInterceptor authHandshakeInterceptor;

  public WebSocketConfig(ChatWebSocketHandler chatWebSocketHandler,
                         AuthHandshakeInterceptor authHandshakeInterceptor) {
    this.chatWebSocketHandler = chatWebSocketHandler;
    this.authHandshakeInterceptor = authHandshakeInterceptor;
  }

  @Override
  public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
    registry.addHandler(chatWebSocketHandler, "/ws")
        // 첫 인터셉터에서 HttpSession 의 모든 속성을 WebSocket 세션 속성으로 복사
        .addInterceptors(new HttpSessionHandshakeInterceptor(), authHandshakeInterceptor)
        .setAllowedOriginPatterns("*");
  }
}
