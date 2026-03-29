package in.capgemini.messaging_service.messaging;

import java.time.Instant;
import java.util.Map;

public record MessageEvent(
        String eventType,
        String performedBy,
        Long messageId,
        Instant occurredAt,
        Map<String, Object> payload) {
}
