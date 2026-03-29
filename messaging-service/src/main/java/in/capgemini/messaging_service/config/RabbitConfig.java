package in.capgemini.messaging_service.config;

import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    public TopicExchange messagingExchange(@Value("${founderlink.messaging.exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue messagingQueue(@Value("${founderlink.messaging.queue}") String queueName) {
        return new Queue(queueName, true);
    }

    @Bean
    public Binding messagingBinding(
            Queue messagingQueue,
            TopicExchange messagingExchange,
            @Value("${founderlink.messaging.routing-key}") String routingKey) {
        return BindingBuilder.bind(messagingQueue).to(messagingExchange).with(routingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public ApplicationRunner rabbitDeclarationInitializer(
            AmqpAdmin amqpAdmin,
            Queue messagingQueue,
            TopicExchange messagingExchange,
            Binding messagingBinding) {
        return args -> {
            amqpAdmin.declareExchange(messagingExchange);
            amqpAdmin.declareQueue(messagingQueue);
            amqpAdmin.declareBinding(messagingBinding);
        };
    }
}
