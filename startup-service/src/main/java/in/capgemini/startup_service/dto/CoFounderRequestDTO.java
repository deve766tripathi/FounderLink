package in.capgemini.startup_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CoFounderRequestDTO {

    @NotBlank(message = "Role is required")
    private String role;

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}
    
}