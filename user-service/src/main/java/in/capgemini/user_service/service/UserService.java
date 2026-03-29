package in.capgemini.user_service.service;

import in.capgemini.user_service.dto.UserRequestDTO;
import in.capgemini.user_service.entity.UserProfile;
import java.util.List;

public interface UserService {
    UserProfile create(UserRequestDTO dto);
    UserProfile update(Long id, UserRequestDTO dto);
    UserProfile getById(Long id);
    List<UserProfile> getAll();
}