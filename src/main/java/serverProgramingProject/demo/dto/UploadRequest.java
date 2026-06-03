package serverProgramingProject.demo.dto;

// 플레이리스트 등록 요청 DTO
public class UploadRequest {

  private String title;
  private String url;
  private String emotion;

  public String getTitle() {
    return title;
  }

  public String getUrl() {
    return url;
  }

  public String getEmotion() {
    return emotion;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public void setUrl(String url) {
    this.url = url;
  }

  public void setEmotion(String emotion) {
    this.emotion = emotion;
  }
}
