package com.example.Backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
@Configuration
public class RabbitConfig {

    @Bean
    public Queue factoryQueue() { return new Queue("factory.production", true); }
    @Bean
    public Queue warehouseQueue() {
        return new Queue("warehouse.telemetry", true);
    }
    @Bean
    public Queue vehicleQueue() { return new Queue("vehicle.telemetry", true); }
    @Bean
    public Queue heartbeatQueue() {
        return new Queue("heartbeat", true);
    }
    @Bean
    public Jackson2JsonMessageConverter converter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {

        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter());

        return factory;
    }

}