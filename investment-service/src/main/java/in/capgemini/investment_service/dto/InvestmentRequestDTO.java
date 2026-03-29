package in.capgemini.investment_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InvestmentRequestDTO {

    @NotNull(message = "Startup ID is required")
    private Long startupId;

    @Min(value = 100, message = "Minimum investment is 100")
    private double amount;

	public Long getStartupId() {
		return startupId;
	}

	public void setStartupId(Long startupId) {
		this.startupId = startupId;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}
    
}