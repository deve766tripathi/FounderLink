package in.capgemini.startup_service.repository;

import in.capgemini.startup_service.entities.Investment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestmentRepository extends JpaRepository<Investment, Long> {
}