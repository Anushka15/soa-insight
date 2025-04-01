package com.example.messaging;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.adapter.MessageListenerAdapter;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DynamicResultDeployListener {

    private final ConnectionFactory connectionFactory;

    @Autowired
    public DynamicResultDeployListener(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void createListener(String queueName, Object listener, String methodName) {
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setQueueNames(queueName);
        MessageListenerAdapter adapter = new MessageListenerAdapter(listener, methodName);
        adapter.setMessageConverter(new Jackson2JsonMessageConverter());
        container.setMessageListener(adapter);
        container.start();
    }
}