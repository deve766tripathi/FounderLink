package in.capgemini.startup_service.repository;

import in.capgemini.startup_service.entities.Startup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StartupRepository extends JpaRepository<Startup, Long> {
}