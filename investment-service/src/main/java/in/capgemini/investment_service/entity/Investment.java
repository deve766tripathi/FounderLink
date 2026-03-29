package in.capgemini.investment_service.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long startupId;
    private String investorEmail;
    private double amount;
    private String status; // PENDING, APPROVED, etc.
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
	public String getInvestorEmail() {
		return investorEmail;
	}
	public void setInvestorEmail(String investorEmail) {
		this.investorEmail = investorEmail;
	}
	public double getAmount() {
		return amount;
	}
	public void setAmount(double amount) {
		this.amount = amount;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
    
}