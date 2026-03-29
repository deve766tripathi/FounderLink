package in.capgemini.user_service.repository;

import in.capgemini.user_service.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserProfile, Long> {
}