package com.rj.stu.stuManagement.rabbitmq;

import com.rabbitmq.client.Channel;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class Consumer4All {
    @Autowired
    RabbitTemplate rabbitTemplate;


    @RabbitListener(queues = {"jiandanmsg3"})
    public void doMsg(String msg, Message message, Channel channel) throws Exception{
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        System.out.println("============================="+body);
    }
}
