package serverProgramingProject.demo.common.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;

public final class YoutubeUrlParser {

  private YoutubeUrlParser() {
  }

  // YouTube URL 에서 v 와 list 쿼리 파라미터를 추출한다.
  public static ParsedYoutubeUrl parse(String url) {
    if (url == null || url.isBlank()) {
      return new ParsedYoutubeUrl("", "");
    }

    try {
      URI uri = new URI(url);
      Map<String, String> params = parseQuery(uri.getRawQuery());
      String videoId = params.getOrDefault("v", "");
      String listId = params.getOrDefault("list", "");
      return new ParsedYoutubeUrl(videoId, listId);
    } catch (URISyntaxException e) {
      return new ParsedYoutubeUrl("", "");
    }
  }

  private static Map<String, String> parseQuery(String rawQuery) {
    Map<String, String> result = new HashMap<>();
    if (rawQuery == null || rawQuery.isEmpty()) {
      return result;
    }
    for (String pair : rawQuery.split("&")) {
      int idx = pair.indexOf('=');
      if (idx < 0) {
        result.putIfAbsent(pair, "");
      } else {
        String key = pair.substring(0, idx);
        String value = pair.substring(idx + 1);
        result.putIfAbsent(key, value);
      }
    }
    return result;
  }

  public record ParsedYoutubeUrl(String videoId, String listId) {
  }
}
