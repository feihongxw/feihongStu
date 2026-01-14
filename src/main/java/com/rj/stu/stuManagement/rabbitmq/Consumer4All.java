package com.rj.stu.stuManagement.rabbitmq;

import com.rabbitmq.client.Channel;

import com.rj.stu.stuManagement.UploadFile.FileService;
import com.rj.stu.stuManagement.excelinout.ExcelService;
import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

@Component
public class Consumer4All {
    @Autowired
    RabbitTemplate rabbitTemplate;


    @RabbitListener(queues = {"dlx.queue"})
    @UtimeAnnotation(add = true, tname = "dlx.queue", type = "insert", describe = "consumer delay message")
    public void doMsg(Message message ) throws Exception{
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        System.out.println("已消费============================="+body);
    }
    @RabbitListener(queues = {"msgCompletableFuture"})
    @UtimeAnnotation(add = true, tname = "msgCompletableFuture", type = "insert", describe = "测试completableFuture")
    public void doCompletableFuture(Message message ) throws Exception{
        Long sl=System.currentTimeMillis();
        UserService userService=new UserService();
        CartService cartService=new CartService();
        OrderService orderService=new OrderService();
        CompletableFuture<Boolean> userCF=CompletableFuture.supplyAsync(userService::insert);
        CompletableFuture<Boolean> cartCF=CompletableFuture.supplyAsync(cartService::insert);
        CompletableFuture<Boolean> orderCF=CompletableFuture.supplyAsync(orderService::insert);
        userCF.get();
        cartCF.get();
        userCF.get();
        System.out.println();



    }
    public class UserService{
        public Boolean insert(){

            System.out.println("UserService insert begin");
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("UserService insert end");
            return true;
        }
    }
    public class CartService{
        public Boolean insert(){

            System.out.println("CartService insert begin");
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("CartService insert end");
            return true;
        }
    }
    public class OrderService{
        public Boolean insert(){

            System.out.println("OrderService insert begin");
            try {
                Thread.sleep(4000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("OrderService insert end");
            return true;
        }
    }
}
