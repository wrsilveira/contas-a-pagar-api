package br.com.desafio.contaspagar.infrastructure.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;

@Configuration
@EnableRabbit
public class RabbitMqConfig {

    @Bean
    public MessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

    @Bean
    public DirectExchange importExchange(@Value("${app.rabbit.import-exchange}") String exchange) {
        return new DirectExchange(exchange);
    }

    @Bean
    public Queue importQueue(@Value("${app.rabbit.import-queue}") String queue) {
        return new Queue(queue, true);
    }

    @Bean
    public Binding importBinding(Queue importQueue,
                                 DirectExchange importExchange,
                                 @Value("${app.rabbit.import-routing-key}") String routingKey) {
        return BindingBuilder.bind(importQueue).to(importExchange).with(routingKey);
    }
}
