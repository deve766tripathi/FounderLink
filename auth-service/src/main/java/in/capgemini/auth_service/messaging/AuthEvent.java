package in.capgemini.auth_service.messaging;

import java.time.Instant;
import java.util.Map;

public record AuthEvent(
        String eventType,
        String performedBy,
        Long userId,
        Instant occurredAt,
        Map<String, Object> payload) {
}
