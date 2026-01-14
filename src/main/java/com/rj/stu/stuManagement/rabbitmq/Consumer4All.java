package com.rj.stu.stuManagement.rabbitmq;

import com.rabbitmq.client.Channel;

import com.rj.stu.stuManagement.UploadFile.FileService;
import com.rj.stu.stuManagement.excelinout.ExcelService;
import com.rj.stu.stuManagement.utils.CartService;
import com.rj.stu.stuManagement.utils.OrderService;
import com.rj.stu.stuManagement.utils.UserService;
import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Component
public class Consumer4All {
    @Autowired
    RabbitTemplate rabbitTemplate;

    @Autowired  // 通过 Spring 注入（确保 CartService 是 @Component）
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private Consumer4All selfProxy; // ⭐ Spring 会自动注入代理对象


    @RabbitListener(queues = {"dlx.queue"})
    @UtimeAnnotation(add = true, tname = "dlx.queue", type = "insert", describe = "consumer delay message")
    public void doMsg(Message message ) throws Exception{
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        System.out.println("已消费============================="+body);
    }
    @RabbitListener(queues = {"msgCompletableFuture"})
    @UtimeAnnotation(add = true, tname = "msgCompletableFuture", type = "msgCompletableFuture", describe = "测试completableFuture")
    public void doCompletableFuture() throws Exception{
        selfProxy.supplyAsync();
        selfProxy.allof();
        selfProxy.anyOf();
        selfProxy.completedFutureAllOf();
        selfProxy.thenApplyAllOf();

    }

    /**
     * (orderService->cartService)h和  userSer并行vice
     * @throws InterruptedException
     * @throws ExecutionException
     */

    @UtimeAnnotation(add = true, tname = "thenApplyAllOf", type = "thenApplyAllOf", describe = "allof")
    public void thenApplyAllOf() throws InterruptedException, ExecutionException {
        CompletableFuture<Boolean> userCF=CompletableFuture.supplyAsync(userService::insert);
        CompletableFuture<Boolean> orderCF=CompletableFuture.supplyAsync(orderService::insert);
        CompletableFuture<Boolean> cartCF=orderCF.thenApply(order->cartService.insert());
        CompletableFuture<Void> allof=CompletableFuture.allOf(userCF,cartCF);
        allof.get();

    }


    /**
     * 1:userService  2:cartService、orderService
     * @throws InterruptedException
     * @throws ExecutionException
     */

    @UtimeAnnotation(add = true, tname = "completedFutureAllOf", type = "completedFutureAllOf", describe = "allof")
    public void completedFutureAllOf() throws InterruptedException, ExecutionException {
        CompletableFuture<Boolean> userCF=CompletableFuture.completedFuture(userService.insert());
        userCF.get();
        CompletableFuture<Boolean> cartCF=CompletableFuture.supplyAsync(cartService::insert);
        CompletableFuture<Boolean> orderCF=CompletableFuture.supplyAsync(orderService::insert);
        CompletableFuture<Object> aof=CompletableFuture.anyOf(cartCF,orderCF);
        aof.get();
    }
    @UtimeAnnotation(add = true, tname = "anyOf", type = "anyOf", describe = "allof")
    public void anyOf() throws InterruptedException, ExecutionException {
        CompletableFuture<Boolean> userCF=CompletableFuture.completedFuture(userService.insert());
        userCF.get();
        CompletableFuture<Boolean> cartCF=CompletableFuture.supplyAsync(cartService::insert);
        CompletableFuture<Boolean> orderCF=CompletableFuture.supplyAsync(orderService::insert);
        CompletableFuture<Object> aof=CompletableFuture.anyOf(cartCF,orderCF);
        aof.get();
    }
    @UtimeAnnotation(add = true, tname = "allof", type = "allof", describe = "allof")
    public void allof() throws InterruptedException, ExecutionException {
        CompletableFuture<Boolean> userCF=CompletableFuture.supplyAsync(userService::insert);
        CompletableFuture<Boolean> cartCF=CompletableFuture.supplyAsync(cartService::insert);
        CompletableFuture<Boolean> orderCF=CompletableFuture.supplyAsync(orderService::insert);
        CompletableFuture<Void> allof=CompletableFuture.allOf(userCF,cartCF,orderCF);
        allof.get();
    }

    @UtimeAnnotation(add = true, tname = "supplyAsync", type = "supplyAsync", describe = "supplyAsync")
    public void supplyAsync() throws InterruptedException, ExecutionException {
//        CompletableFuture<Boolean> userCF=CompletableFuture.supplyAsync(()->selfProxy.userService.insert());
//        CompletableFuture<Boolean> cartCF=CompletableFuture.supplyAsync(()->selfProxy.cartService.insert());
//        CompletableFuture<Boolean> orderCF=CompletableFuture.supplyAsync(()->selfProxy.orderService.insert());

        CompletableFuture<Boolean> userCF=CompletableFuture.supplyAsync(userService::insert);
        CompletableFuture<Boolean> cartCF=CompletableFuture.supplyAsync(cartService::insert);
        CompletableFuture<Boolean> orderCF=CompletableFuture.supplyAsync(orderService::insert);
        userCF.get();
        cartCF.get();
        orderCF.get();
    }

}
