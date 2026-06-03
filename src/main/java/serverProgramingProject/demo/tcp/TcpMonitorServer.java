package serverProgramingProject.demo.tcp;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TcpMonitorServer {

  private static final Logger log = LoggerFactory.getLogger(TcpMonitorServer.class);
  private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

  @Value("${app.tcp.port}")
  private int port;

  private ServerSocket serverSocket;
  private Thread acceptThread;
  private final List<Socket> clients = new CopyOnWriteArrayList<>();
  private ScheduledExecutorService pushScheduler;
  private volatile boolean running = false;

  @PostConstruct
  public void start() throws IOException {
    serverSocket = new ServerSocket(port);
    running = true;

    acceptThread = new Thread(this::acceptLoop, "tcp-monitor-accept");
    acceptThread.setDaemon(true);
    acceptThread.start();

    pushScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
      Thread t = new Thread(r, "tcp-monitor-pusher");
      t.setDaemon(true);
      return t;
    });
    pushScheduler.scheduleAtFixedRate(this::pushStatus, 5, 5, TimeUnit.SECONDS);

    log.info("TCP 소켓 서버가 {}번 포트에서 실행 중입니다.", port);
  }

  private void acceptLoop() {
    while (running) {
      try {
        Socket socket = serverSocket.accept();
        clients.add(socket);
        log.info("[TCP 서버] 클라이언트가 접속했습니다.");
        send(socket, "서버 상태 모니터링을 시작합니다.\n");

        Thread reader = new Thread(() -> handleClient(socket), "tcp-monitor-reader");
        reader.setDaemon(true);
        reader.start();
      } catch (IOException e) {
        if (running) {
          log.warn("[TCP 서버] accept 오류: {}", e.getMessage());
        }
      }
    }
  }

  // 클라이언트 입력 로깅 + 종료 처리
  private void handleClient(Socket socket) {
    try (InputStream in = socket.getInputStream()) {
      byte[] buf = new byte[1024];
      int read;
      while ((read = in.read(buf)) != -1) {
        String received = new String(buf, 0, read, StandardCharsets.UTF_8).trim();
        log.info("[TCP 서버] 클라이언트로부터 받음: {}", received);
      }
      log.info("[TCP 서버] 클라이언트 접속이 종료되었습니다.");
    } catch (IOException e) {
      log.warn("[TCP 서버] 에러: {}", e.getMessage());
    } finally {
      clients.remove(socket);
      try {
        socket.close();
      } catch (IOException ignored) {
      }
    }
  }

  private void pushStatus() {
    String message = "[서버 푸시] 상태: OK (시간: " + LocalTime.now().format(TIME_FORMAT) + ")\n";
    for (Socket client : clients) {
      send(client, message);
    }
  }

  private void send(Socket socket, String text) {
    try {
      OutputStream out = socket.getOutputStream();
      out.write(text.getBytes(StandardCharsets.UTF_8));
      out.flush();
    } catch (IOException e) {
      clients.remove(socket);
    }
  }

  @PreDestroy
  public void stop() {
    running = false;
    if (pushScheduler != null) {
      pushScheduler.shutdownNow();
    }
    for (Socket client : clients) {
      try {
        client.close();
      } catch (IOException ignored) {
      }
    }
    clients.clear();
    if (serverSocket != null) {
      try {
        serverSocket.close();
      } catch (IOException ignored) {
      }
    }
    if (acceptThread != null) {
      acceptThread.interrupt();
    }
  }
}
