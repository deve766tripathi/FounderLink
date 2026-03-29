package in.capgemini.investment_service.repository;

import in.capgemini.investment_service.entity.Investment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvestmentRepository extends JpaRepository<Investment, Long> {

    List<Investment> findByStartupId(Long startupId);

    List<Investment> findByInvestorEmail(String investorEmail);
}