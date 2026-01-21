package com.project.search_service.Config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // File events exchange (shared with coordinator-service)
    public static final String FILE_EVENTS_EXCHANGE = "file.events.exchange";

    // Tag update events
    public static final String TAG_UPDATE_QUEUE = "search.tag.update.queue";
    public static final String FILE_TAG_UPDATE_ROUTING_KEY = "file.tags.update";

    @Bean
    public TopicExchange fileEventsExchange() {
        return new TopicExchange(FILE_EVENTS_EXCHANGE);
    }

    @Bean
    public Queue tagUpdateQueue() {
        return QueueBuilder.durable(TAG_UPDATE_QUEUE).build();
    }

    @Bean
    public Binding tagUpdateBinding(Queue tagUpdateQueue, TopicExchange fileEventsExchange) {
        return BindingBuilder
                .bind(tagUpdateQueue)
                .to(fileEventsExchange)
                .with(FILE_TAG_UPDATE_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
