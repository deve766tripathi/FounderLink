package in.capgemini.team_service.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TeamJoinDTO {

    @NotNull(message = "Startup ID required")
    private Long startupId;

	public Long getStartupId() {
		return startupId;
	}

	public void setStartupId(Long startupId) {
		this.startupId = startupId;
	}
    
}