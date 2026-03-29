package in.capgemini.startup_service.messaging;

import org.springframework.context.annotation.Primary;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@Primary
@ConditionalOnProperty(prefix = "founderlink.messaging", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoOpStartupEventPublisher implements StartupEventPublisher {

    @Override
    public void publish(StartupEvent event) {
        // Messaging stays optional until RabbitMQ is enabled for this service.
    }
}
