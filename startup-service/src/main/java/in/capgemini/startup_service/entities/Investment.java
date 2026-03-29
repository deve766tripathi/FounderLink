package in.capgemini.startup_service.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
    
}