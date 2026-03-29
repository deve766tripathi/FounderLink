package in.capgemini.investment_service.messaging;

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
public class RabbitInvestmentEventPublisher implements InvestmentEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(RabbitInvestmentEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchangeName;
    private final String routingKey;

    public RabbitInvestmentEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${founderlink.messaging.exchange}") String exchangeName,
            @Value("${founderlink.messaging.routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
    }

    @Override
    public void publish(InvestmentEvent event) {
        try {
            rabbitTemplate.convertAndSend(exchangeName, routingKey, event);
        } catch (AmqpException ex) {
            logger.warn("Unable to publish investment event {}: {}", event.eventType(), ex.getMessage());
        }
    }
}
