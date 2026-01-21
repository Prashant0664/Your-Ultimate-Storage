package com.project.coordinator_service.Config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {

    // Legacy exchange for search indexing (backward compatibility)
    public static final String EXCHANGE = "s3.exchange";
    public static final String QUEUE = "search.indexing.queue";
    public static final String ROUTING_KEY = "file.upload.key";

    // File events exchange (for snapshot-service and other consumers)
    public static final String FILE_EVENTS_EXCHANGE = "file.events.exchange";
    public static final String FILE_UPLOAD_ROUTING_KEY = "file.upload.new";

    // Snapshot events queue (for receiving thumbnail completion events)
    public static final String SNAPSHOT_EVENTS_QUEUE = "coordinator.snapshot.events.queue";
    public static final String SNAPSHOT_CREATED_ROUTING_KEY = "snapshot.created";

    // Tag update events (for search service sync)
    public static final String FILE_TAG_UPDATE_ROUTING_KEY = "file.tags.update";

    // Legacy search indexing queue
    @Bean
    public Queue searchIndexingQueue() {
        return new Queue(QUEUE, true); // durable queue
    }

    // Legacy direct exchange
    @Bean
    public DirectExchange legacyExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Binding searchIndexingBinding(Queue searchIndexingQueue, DirectExchange legacyExchange) {
        return BindingBuilder.bind(searchIndexingQueue).to(legacyExchange).with(ROUTING_KEY);
    }

    // File events topic exchange (shared with snapshot-service)
    @Bean
    public TopicExchange fileEventsExchange() {
        return new TopicExchange(FILE_EVENTS_EXCHANGE);
    }

    // Queue for receiving snapshot completion events
    @Bean
    public Queue snapshotEventsQueue() {
        return QueueBuilder.durable(SNAPSHOT_EVENTS_QUEUE).build();
    }

    // Binding: snapshot events queue binds to file events exchange
    @Bean
    public Binding snapshotEventsBinding(Queue snapshotEventsQueue, TopicExchange fileEventsExchange) {
        return BindingBuilder
                .bind(snapshotEventsQueue)
                .to(fileEventsExchange)
                .with(SNAPSHOT_CREATED_ROUTING_KEY);
    }

    // Crucial: This converts Java Objects to JSON for the queue
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}