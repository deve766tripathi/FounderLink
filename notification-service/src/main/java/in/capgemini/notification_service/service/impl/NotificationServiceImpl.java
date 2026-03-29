package in.capgemini.notification_service.service.impl;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import in.capgemini.notification_service.dto.NotificationRequestDTO;
import in.capgemini.notification_service.entity.Notification;
import in.capgemini.notification_service.exception.ResourceNotFoundException;
import in.capgemini.notification_service.messaging.NotificationEvent;
import in.capgemini.notification_service.messaging.NotificationEventPublisher;
import in.capgemini.notification_service.repository.NotificationRepository;
import in.capgemini.notification_service.service.NotificationService;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    @Autowired
    private NotificationRepository repo;

    @Autowired
    private NotificationEventPublisher notificationEventPublisher;

    @Override
    @CacheEvict(value = "user-notifications", key = "#dto.userEmail")
    public Notification send(NotificationRequestDTO dto) {
        logger.info("Sending notification to {}", dto.getUserEmail());

        Notification notification = new Notification();
        notification.setUserEmail(dto.getUserEmail());
        notification.setMessage(dto.getMessage());
        notification.setType(dto.getType());
        notification.setCreatedAt(LocalDateTime.now());

        Notification saved = repo.save(notification);
        notificationEventPublisher.publish(buildEvent(
                "NOTIFICATION_SENT",
                "system",
                saved.getId(),
                Map.of(
                        "userEmail", saved.getUserEmail(),
                        "type", saved.getType(),
                        "createdAt", saved.getCreatedAt().toString())));

        return saved;
    }

    @Override
    @Cacheable(value = "user-notifications", key = "#email")
    public List<Notification> getUserNotifications(String email) {
        logger.info("Fetching notifications for {}", email);

        List<Notification> list = repo.findByUserEmail(email);

        if (list.isEmpty()) {
            throw new ResourceNotFoundException("No notifications found");
        }

        return list;
    }

    private NotificationEvent buildEvent(
            String eventType,
            String performedBy,
            Long notificationId,
            Map<String, Object> payload) {
        return new NotificationEvent(eventType, performedBy, notificationId, Instant.now(), payload);
    }
}
