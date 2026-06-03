package serverProgramingProject.demo.dto;

import java.util.List;

public record FriendListResponse(List<FriendRow> friends, List<FriendRow> requests) {
}
