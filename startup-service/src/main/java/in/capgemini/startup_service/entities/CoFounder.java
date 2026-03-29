package in.capgemini.startup_service.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class CoFounder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long startupId;
    private String coFounderEmail;
    private String role;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getStartupId() {
		return startupId;
	}
	public void setStartupId(Long startupId) {
		this.startupId = startupId;
	}
	public String getCoFounderEmail() {
		return coFounderEmail;
	}
	public void setCoFounderEmail(String coFounderEmail) {
		this.coFounderEmail = coFounderEmail;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
    
}