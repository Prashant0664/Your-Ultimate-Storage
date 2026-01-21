package com.project.snapshot_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${snapshot.queue.name}")
    private String snapshotQueueName;

    @Value("${snapshot.exchange.name}")
    private String fileEventsExchange;

    @Value("${snapshot.routing-key.upload}")
    private String uploadRoutingKey;

    @Value("${snapshot.dlx.exchange}")
    private String dlxExchange;

    @Value("${snapshot.dlx.queue}")
    private String dlxQueue;

    @Value("${snapshot.dlx.routing-key}")
    private String dlxRoutingKey;

    // Main Queue for receiving file upload events
    @Bean
    public Queue snapshotGenerationQueue() {
        return QueueBuilder.durable(snapshotQueueName)
                .withArgument("x-dead-letter-exchange", dlxExchange)
                .withArgument("x-dead-letter-routing-key", dlxRoutingKey)
                .build();
    }

    // File Events Exchange (should already exist from coordinator-service)
    @Bean
    public TopicExchange fileEventsExchange() {
        return new TopicExchange(fileEventsExchange);
    }

    // Binding: snapshot queue binds to file events exchange with routing key pattern
    @Bean
    public Binding snapshotQueueBinding(Queue snapshotGenerationQueue, TopicExchange fileEventsExchange) {
        return BindingBuilder
                .bind(snapshotGenerationQueue)
                .to(fileEventsExchange)
                .with(uploadRoutingKey);
    }

    // Dead Letter Exchange for failed messages
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(dlxExchange);
    }

    // Retry Queue with TTL - messages will be requeued after 30 seconds
    @Bean
    public Queue retryQueue() {
        return QueueBuilder.durable(dlxQueue)
                .withArgument("x-message-ttl", 30000) // 30 seconds
                .withArgument("x-dead-letter-exchange", fileEventsExchange)
                .withArgument("x-dead-letter-routing-key", "file.upload.retry")
                .build();
    }

    // Binding: retry queue binds to DLX
    @Bean
    public Binding retryQueueBinding(Queue retryQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder
                .bind(retryQueue)
                .to(deadLetterExchange)
                .with(dlxRoutingKey);
    }

    // JSON Message Converter
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitTemplate with JSON converter
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
