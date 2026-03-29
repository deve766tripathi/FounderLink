package in.capgemini.startup_service.config;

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
    public TopicExchange startupExchange(
            @Value("${founderlink.messaging.exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue startupQueue(@Value("${founderlink.messaging.queue}") String queueName) {
        return new Queue(queueName, true);
    }

    @Bean
    public Binding startupBinding(
            Queue startupQueue,
            TopicExchange startupExchange,
            @Value("${founderlink.messaging.routing-key}") String routingKey) {
        return BindingBuilder.bind(startupQueue).to(startupExchange).with(routingKey);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public ApplicationRunner rabbitDeclarationInitializer(
            AmqpAdmin amqpAdmin,
            Queue startupQueue,
            TopicExchange startupExchange,
            Binding startupBinding) {
        return args -> {
            amqpAdmin.declareExchange(startupExchange);
            amqpAdmin.declareQueue(startupQueue);
            amqpAdmin.declareBinding(startupBinding);
        };
    }
}
