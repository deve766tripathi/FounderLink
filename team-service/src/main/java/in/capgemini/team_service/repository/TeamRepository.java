package in.capgemini.team_service.repository;

import in.capgemini.team_service.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamRepository extends JpaRepository<TeamMember, Long> {

    List<TeamMember> findByStartupId(Long startupId);

    boolean existsByStartupIdAndUserEmail(Long startupId, String email);
}