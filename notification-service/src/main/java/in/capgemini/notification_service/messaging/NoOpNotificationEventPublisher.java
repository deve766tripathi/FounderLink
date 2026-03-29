package in.capgemini.notification_service.messaging;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
@ConditionalOnProperty(prefix = "founderlink.messaging", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoOpNotificationEventPublisher implements NotificationEventPublisher {

    @Override
    public void publish(NotificationEvent event) {
        // Messaging stays optional until RabbitMQ is enabled for this service.
    }
}
