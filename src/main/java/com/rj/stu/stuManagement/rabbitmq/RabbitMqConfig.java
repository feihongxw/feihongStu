package com.rj.stu.stuManagement.rabbitmq;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.*;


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
    // 死信交换机
    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange("dlx.exchange", true, false);
    }

    // 死信队列
    @Bean
    public Queue dlxQueue() {
        return QueueBuilder.durable("dlx.queue").build();
    }

    // 绑定死信队列到死信交换机
    @Bean
    public Binding dlxBinding() {
        return BindingBuilder.bind(dlxQueue())
                .to(dlxExchange())
                .with("dlx.routing.key");
    }

    // 延迟队列（绑定DLX）
    @Bean
    public Queue delayQueue() {
        return QueueBuilder.durable("delay.queue")
                .withArgument("x-dead-letter-exchange", "dlx.exchange")     // 指定DLX
                .withArgument("x-dead-letter-routing-key", "dlx.routing.key") // 指定DLX的路由键
                .build();
    }
    @Bean
    public Queue msgCompletableFuture(){
        return QueueBuilder.durable("msgCompletableFuture").build();
    }
}
