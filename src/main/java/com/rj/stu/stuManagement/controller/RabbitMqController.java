package com.rj.stu.stuManagement.controller;

import com.rj.stu.stuManagement.utils.Utils;
import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Controller
public class RabbitMqController {
    @Autowired
    RabbitTemplate rabbitTemplate;
    @Autowired
    private RabbitMqController selfProxy; // 注入自身代理
    private final static String DLX_QUEUE = "dlx.queue";
    @RequestMapping("/rabbitmqsend")
    public String  sendmsg(Model model){
        MessageProperties messageProperties=new MessageProperties();
        messageProperties.setExpiration("10000");
        String msg1="rabbitmqchongxinrudui";
        String msg2="rabbitmqfeichongxinrudui";
        Message message1=new Message(msg1.getBytes(),messageProperties);
        Message message2=new Message(msg2.getBytes(),messageProperties);

        rabbitTemplate.convertAndSend("jiandanmsg1", Utils.secureRandomString(30).getBytes());
        rabbitTemplate.convertAndSend("jiandanmsg2",message2);

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedTime = now.format(formatter);
        model.addAttribute("message", "success！"+formattedTime);
        com.github.javafaker.Faker faker = new com.github.javafaker.Faker(Locale.CHINA);
        String msg=faker.address().fullAddress();
        System.out.println("================="+msg+"=======================");
        selfProxy.sendDelayedMessage(msg,10000);
        rabbitTemplate.convertAndSend("msgCompletableFuture","msgCompletableFuture"+System.currentTimeMillis());
        return "success";

    }
    @UtimeAnnotation(add = true, tname = "dlx.queue", type = "insert", describe = "producer delay message")
    public void sendDelayedMessage(String message, int delayInMillis) {
        // 设置消息属性（TTL）
        MessageProperties properties = new MessageProperties();
        properties.setExpiration(String.valueOf(delayInMillis)); // 消息级别的TTL

        // 创建消息
        Message rabbitMessage = new Message(message.getBytes(), properties);

        // 发送到延迟队列
        rabbitTemplate.send("delay.queue", rabbitMessage);
        System.out.println(" [x] Sent delayed message: " + message + " with TTL=" + delayInMillis + "ms");
    }

}
