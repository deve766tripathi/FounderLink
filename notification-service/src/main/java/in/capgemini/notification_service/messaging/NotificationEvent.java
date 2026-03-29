package in.capgemini.notification_service.messaging;

import java.time.Instant;
import java.util.Map;

public record NotificationEvent(
        String eventType,
        String performedBy,
        Long notificationId,
        Instant occurredAt,
        Map<String, Object> payload) {
}
