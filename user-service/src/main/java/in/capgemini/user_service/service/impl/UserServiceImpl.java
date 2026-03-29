package in.capgemini.user_service.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import in.capgemini.user_service.dto.UserRequestDTO;
import in.capgemini.user_service.entity.UserProfile;
import in.capgemini.user_service.exception.ResourceNotFoundException;
import in.capgemini.user_service.messaging.UserEvent;
import in.capgemini.user_service.messaging.UserEventPublisher;
import in.capgemini.user_service.repository.UserRepository;
import in.capgemini.user_service.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserRepository repo;

    @Autowired
    private UserEventPublisher userEventPublisher;

    @Override
    @CacheEvict(value = {"users", "user-list"}, allEntries = true)
    public UserProfile create(UserRequestDTO dto) {
        logger.info("Creating user: {}", dto.getEmail());

        UserProfile user = new UserProfile();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setSkills(dto.getSkills());
        user.setExperience(dto.getExperience());
        user.setBio(dto.getBio());

        UserProfile saved = repo.save(user);
        userEventPublisher.publish(buildEvent("USER_CREATED", saved));
        return saved;
    }

    @Override
    @CacheEvict(value = {"users", "user-list"}, allEntries = true)
    public UserProfile update(Long id, UserRequestDTO dto) {
        logger.info("Updating user: {}", id);

        UserProfile existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setSkills(dto.getSkills());
        existing.setExperience(dto.getExperience());
        existing.setBio(dto.getBio());

        UserProfile saved = repo.save(existing);
        userEventPublisher.publish(buildEvent("USER_UPDATED", saved));
        return saved;
    }

    @Override
    @Cacheable(value = "users", key = "#id")
    public UserProfile getById(Long id) {
        logger.info("Fetching user: {}", id);

        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    @Cacheable("user-list")
    public List<UserProfile> getAll() {
        return repo.findAll();
    }

    private UserEvent buildEvent(String eventType, UserProfile user) {
        return new UserEvent(
            eventType,
            user.getEmail(),
            user.getId(),
            Instant.now(),
            Map.of(
                "name", user.getName(),
                "email", user.getEmail()
            )
        );
    }
}
