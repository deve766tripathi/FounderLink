package in.capgemini.investment_service.service;

import in.capgemini.investment_service.dto.InvestmentRequestDTO;
import in.capgemini.investment_service.entity.Investment;

import org.springframework.security.core.Authentication;

import java.util.List;

public interface InvestmentService {

    Investment createInvestment(InvestmentRequestDTO dto, Authentication auth);

    List<Investment> getByStartup(Long startupId);

    List<Investment> getByInvestor(Authentication auth);
}