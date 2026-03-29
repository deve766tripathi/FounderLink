package in.capgemini.startup_service.messaging;

import java.time.Instant;
import java.util.Map;

public record StartupEvent(
        String eventType,
        String performedBy,
        Long startupId,
        Instant occurredAt,
        Map<String, Object> payload) {
}
