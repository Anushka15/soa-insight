package com.example.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "soa-insight-exchange";
    public static final String DEPLOY_EVENTS_QUEUE = "deploy-events";
    public static final String RESULT_DEPLOY_EVENTS_QUEUE = "result-ploy-events";
    public static final String DEPLOY_ROUTING_KEY = "deploy.#";
    public static final String RESULT_DEPLOY_ROUTING_KEY = "result-deploy.#";

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue deployEventsQueue() {
        return new Queue(DEPLOY_EVENTS_QUEUE, true);
    }

    @Bean
    public Queue resultDeployEventsQueue() {
        return new Queue(RESULT_DEPLOY_EVENTS_QUEUE, true);
    }


    @Bean
    public Binding deployBinding(Queue deployEventsQueue, TopicExchange exchange) {
        return BindingBuilder.bind(deployEventsQueue).to(exchange).with(DEPLOY_ROUTING_KEY);
    }

    @Bean
    public Binding resultDeployBinding(Queue resultDeployEventsQueue, TopicExchange exchange) {
        return BindingBuilder.bind(resultDeployEventsQueue).to(exchange).with(RESULT_DEPLOY_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}