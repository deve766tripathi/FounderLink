package in.capgemini.team_service.messaging;

import java.time.Instant;
import java.util.Map;

public record TeamEvent(
        String eventType,
        String performedBy,
        Long startupId,
        Instant occurredAt,
        Map<String, Object> payload) {
}
