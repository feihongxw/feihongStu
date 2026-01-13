package com.rj.stu.stuManagement.controller;

import com.rj.stu.stuManagement.utils.Utils;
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
import java.util.Map;

@Controller
public class RabbitMqController {
    @Autowired
    RabbitTemplate rabbitTemplate;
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
        return "success";

    }

}
