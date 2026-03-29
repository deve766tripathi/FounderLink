package in.capgemini.auth_service.service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import in.capgemini.auth_service.entities.User;
import in.capgemini.auth_service.exception.DuplicateResourceException;
import in.capgemini.auth_service.exception.InvalidCredentialsException;
import in.capgemini.auth_service.exception.ResourceNotFoundException;
import in.capgemini.auth_service.messaging.AuthEvent;
import in.capgemini.auth_service.messaging.AuthEventPublisher;
import in.capgemini.auth_service.repository.UserRepository;
import in.capgemini.auth_service.security.JwtUtil;

@Service
public class AuthService {

    @Autowired
    private UserRepository repo;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthEventPublisher authEventPublisher;

    @CacheEvict(value = "auth-users", allEntries = true)
    public User register(User user) {
        Optional<User> existingUser = repo.findByEmail(user.getEmail());
        if (existingUser.isPresent()) {
            throw new DuplicateResourceException("User already exists with this email");
        }

        user.setPassword(encoder.encode(user.getPassword()));
        User saved = repo.save(user);
        authEventPublisher.publish(buildEvent(
                "USER_REGISTERED",
                saved.getEmail(),
                saved.getId(),
                Map.of(
                        "email", saved.getEmail(),
                        "role", saved.getRole().name(),
                        "name", String.valueOf(saved.getName()))));
        return saved;
    }

    public String login(LoginRequest request) {
        User user = repo.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        authEventPublisher.publish(buildEvent(
                "USER_LOGGED_IN",
                user.getEmail(),
                user.getId(),
                Map.of(
                        "email", user.getEmail(),
                        "role", user.getRole().name())));

        return token;
    }

    private AuthEvent buildEvent(
            String eventType,
            String performedBy,
            Long userId,
            Map<String, Object> payload) {
        return new AuthEvent(eventType, performedBy, userId, Instant.now(), payload);
    }
}
