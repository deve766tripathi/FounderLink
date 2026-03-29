package in.capgemini.startup_service.repository;

import in.capgemini.startup_service.entities.CoFounder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoFounderRepository extends JpaRepository<CoFounder, Long> {

    boolean existsByStartupIdAndCoFounderEmail(Long startupId, String coFounderEmail);
}