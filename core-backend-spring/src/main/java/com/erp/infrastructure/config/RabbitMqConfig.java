package com.erp.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String ERP_EVENTS_EXCHANGE = "erp.events.exchange";
    public static final String AI_JOBS_QUEUE = "erp.ai.jobs";
    public static final String INVOICE_APPROVED_ROUTING_KEY = "invoice.approved";

    @Bean
    public TopicExchange erpEventsExchange() {
        return new TopicExchange(ERP_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public Queue aiJobsQueue() {
        return new Queue(AI_JOBS_QUEUE, true);
    }

    @Bean
    public Binding aiJobsInvoiceApprovedBinding(Queue aiJobsQueue, TopicExchange erpEventsExchange) {
        return BindingBuilder.bind(aiJobsQueue)
                .to(erpEventsExchange)
                .with(INVOICE_APPROVED_ROUTING_KEY);
    }
}
