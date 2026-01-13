package com.rj.stu.stuManagement.rabbitmq;

import com.rabbitmq.client.Channel;
import com.rj.stu.stuManagement.redis.RedisUtils;
import com.rj.stu.stuManagement.utils.Utils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class Consumer {
    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired
    private RedisUtils redisUtils;


    @RabbitListener(queues = {"jiandanmsg1"})
    public void doMsg(String msg, Message message, Channel channel) throws Exception {
        //if("rabbitmqchongxinrudui".equals(msg)){
        // channel.basicRecover(false);
//            rabbitTemplate.convertAndSend("jiandanmsg3",msg.getBytes());
//        }
        //message.getMessageProperties().setExpiration("10000");

        System.out.println("过期时间" + message.getMessageProperties().getExpiration());
        message.getMessageProperties().setExpiration("10000");
//        rabbitTemplate.convertAndSend("jiandanmsg3",message);
        rabbitTemplate.send("jiandanmsg3", message);


//        if(redisUtils.exists(msg)){
//            System.out.println("已处理过了msg："+msg);
//            redisUtils.set(msg,msg,1L, TimeUnit.SECONDS);
//        }else {
//            redisUtils.set(msg,msg,10L, TimeUnit.MINUTES);
//            System.out.println("处理了msg："+msg);
//        }


        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        System.out.println("=============================" + body);
        String sql;
        ConcurrentHashMap<Integer, Object> map = new ConcurrentHashMap<>();
        //update
//        String sql = "update  rabbitmqlog set rstatus=? where rmsg=? ";
//        ConcurrentHashMap<Integer,Object> map  =new ConcurrentHashMap<>();
//        map.put(1,"status00");
//        map.put(2,"john_doe");

        //delete
        //sql = "delete from  rabbitmqlog where rmsg=? ";
        //insert
        sql = "INSERT INTO rabbitmqlog (rmsg, rstatus,rqueue) VALUES (?, ?,?)";
        map.put(1, body);
        map.put(2, "1");
        map.put(3, "jiandanmsg1");

        Utils.InsertUpdateDelete(sql, map);

    }
}
