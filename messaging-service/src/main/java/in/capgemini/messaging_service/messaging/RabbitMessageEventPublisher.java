package in.capgemini.messaging_service.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
@ConditionalOnProperty(prefix = "founderlink.messaging", name = "enabled", havingValue = "true")
public class RabbitMessageEventPublisher implements MessageEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(RabbitMessageEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchangeName;
    private final String routingKey;

    public RabbitMessageEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${founderlink.messaging.exchange}") String exchangeName,
            @Value("${founderlink.messaging.routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
    }

    @Override
    public void publish(MessageEvent event) {
        try {
            rabbitTemplate.convertAndSend(exchangeName, routingKey, event);
        } catch (AmqpException ex) {
            logger.warn("Unable to publish messaging event {}: {}", event.eventType(), ex.getMessage());
        }
    }
}
