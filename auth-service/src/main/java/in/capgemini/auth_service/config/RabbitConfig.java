package in.capgemini.auth_service.config;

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
    public TopicExchange authExchange(@Value("${founderlink.messaging.exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue authQueue(@Value("${founderlink.messaging.queue}") String queueName) {
        return new Queue(queueName, true);
    }

    @Bean
    public Binding authBinding(
            Queue authQueue,
            TopicExchange authExchange,
            @Value("${founderlink.messaging.routing-key}") String routingKey) {
        return BindingBuilder.bind(authQueue).to(authExchange).with(routingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public ApplicationRunner rabbitDeclarationInitializer(
            AmqpAdmin amqpAdmin,
            Queue authQueue,
            TopicExchange authExchange,
            Binding authBinding) {
        return args -> {
            amqpAdmin.declareExchange(authExchange);
            amqpAdmin.declareQueue(authQueue);
            amqpAdmin.declareBinding(authBinding);
        };
    }
}
