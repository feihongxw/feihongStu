package com.rj.stu.stuManagement.controller;

import com.rj.stu.stuManagement.utils.Utils;
import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Controller
public class RabbitMqController implements ApplicationContextAware {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    private ApplicationContext applicationContext; // 保存Spring上下文

    private final static String DLX_QUEUE = "dlx.queue";

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 获取当前Bean的代理对象（保证AOP生效）
     */
    private RabbitMqController getSelfProxy() {
        return applicationContext.getBean(RabbitMqController.class);
    }

    @RequestMapping("/rabbitmqsend")
    public String sendmsg(Model model) {
        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setExpiration("10000");
        String msg1 = "rabbitmqchongxinrudui";
        String msg2 = "rabbitmqfeichongxinrudui";

        rabbitTemplate.convertAndSend("jiandanmsg1", Utils.secureRandomString(30).getBytes());
        rabbitTemplate.convertAndSend("jiandanmsg2", new Message(msg2.getBytes(), messageProperties));

        // 添加时间戳到返回视图
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        model.addAttribute("message", "success！" + now.format(formatter));

        // 使用代理调用带注解的方法
        String mockMessage = new com.github.javafaker.Faker(Locale.CHINA).address().fullAddress();
        getSelfProxy().sendDelayedMessage(mockMessage, 10000); // ✅ 关键：通过代理调用

        rabbitTemplate.convertAndSend("msgCompletableFuture", "msgCompletableFuture" + System.currentTimeMillis());
        return "success";
    }

    @UtimeAnnotation(add = true, tname = "dlx.queue", type = "send", describe = "producer delay message")
    public void sendDelayedMessage(String message, int delayInMillis) {
        MessageProperties properties = new MessageProperties();
        properties.setExpiration(String.valueOf(delayInMillis));
        Message rabbitMessage = new Message(message.getBytes(), properties);
        rabbitTemplate.send("delay.queue", rabbitMessage);
        System.out.println(" [x] Sent delayed message: " + message + " with TTL=" + delayInMillis + "ms");
    }
}
