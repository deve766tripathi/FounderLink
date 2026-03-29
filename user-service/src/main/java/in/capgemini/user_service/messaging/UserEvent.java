package in.capgemini.user_service.messaging;

import java.time.Instant;
import java.util.Map;

public record UserEvent(
        String eventType,
        String performedBy,
        Long userId,
        Instant occurredAt,
        Map<String, Object> payload) {
}
