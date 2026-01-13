package com.rj.stu.stuManagement.rabbitmq;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {
    @Bean
    public Queue msgJd1(){
       // return QueueBuilder.durable("jiandanmsg3").ttl(10000).build();
        return QueueBuilder.durable("jiandanmsg1").build();

    }
    @Bean
    public Queue msgJd2(){
        return QueueBuilder.durable("jiandanmsg2").build();
    }
    @Bean
    public Queue msgJd3(){
        return QueueBuilder.durable("jiandanmsg3").build();
    }
}
