package in.capgemini.investment_service.messaging;

import java.time.Instant;
import java.util.Map;

public record InvestmentEvent(
        String eventType,
        String performedBy,
        Long investmentId,
        Instant occurredAt,
        Map<String, Object> payload) {
}
