package com.example.config;

import com.example.Utils.Const;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitConfiguration {

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean(name = "mailQueue")
    public Queue emailVerifyQueue(){
        return QueueBuilder
                .durable(Const.MQ_MAIL)
                .deadLetterExchange("dlx.direct")
                .deadLetterRoutingKey("error-message")
                .ttl(3 * 60 * 60 * 1000)
                .build();
    }

    @Bean("errorQueue")
    public Queue dlQueue(){
        return QueueBuilder
                .durable(Const.MQ_ERROR)
                .ttl(24 * 60 * 60 * 1000)
                .build();
    }

    @Bean("errorExchange")
    public Exchange dlExchange(){
        return ExchangeBuilder
                .directExchange("dlx.direct")
                .build();
    }

    @Bean()
    public Binding binding(@Qualifier("errorExchange") Exchange exchange, @Qualifier("errorQueue") Queue queue){
        return BindingBuilder
                .bind(queue)
                .to(exchange)
                .with("error-message")
                .noargs();
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange("exchangeName");  // 你的 exchange 配置
    }

    @SuppressWarnings("removal")
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

}
