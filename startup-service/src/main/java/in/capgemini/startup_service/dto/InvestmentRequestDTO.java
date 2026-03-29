package in.capgemini.startup_service.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class InvestmentRequestDTO {

    @Min(value = 100, message = "Minimum investment is 100")
    private double amount;

	public double getAmount() {
		return amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}
    
}