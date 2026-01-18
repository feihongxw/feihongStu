package com.rj.stu.stuManagement.rabbitmq;

import com.rj.stu.stuManagement.utils.*;
import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Component
public class Consumer4All implements ApplicationContextAware {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    private ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 获取当前Bean的代理对象（保证AOP生效）
     */
    private Consumer4All getSelfProxy() {
        return applicationContext.getBean(Consumer4All.class);
    }

    // RabbitMQ 监听方法
    // -------------------------------------------------------------------

    @RabbitListener(queues = {"dlx.queue"})
    @UtimeAnnotation(add = true, tname = "", type = "", describe = "consumer delay message")
    public void doMsg(Message message) throws Exception {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        System.out.println("已消费=============================" + body);
    }

    @RabbitListener(queues = {"msgCompletableFuture"})
    @UtimeAnnotation(add = true, tname = "", type = "", describe = "测试completableFuture")
    public void doCompletableFuture() throws Exception {
        getSelfProxy().supplyAsync();
        getSelfProxy().allof();
        getSelfProxy().anyOf();
        getSelfProxy().completedFutureAllOf();
        getSelfProxy().thenApplyAllOf();
    }

    // CompletableFuture 操作方法（带注解）
    // -------------------------------------------------------------------

    @UtimeAnnotation(add = true, tname = "thenApplyAllOf", type = "thenApplyAllOf", describe = "thenApplyAllOf")
    public void thenApplyAllOf() throws InterruptedException, ExecutionException {
        CompletableFuture<Boolean> userCF = CompletableFuture.supplyAsync(userService::insert);
        CompletableFuture<Boolean> orderCF = CompletableFuture.supplyAsync(orderService::insert);
        CompletableFuture<Boolean> cartCF = orderCF.thenApply(order -> cartService.insert());
        CompletableFuture<Void> allof = CompletableFuture.allOf(userCF, cartCF);
        allof.get();
    }

    @UtimeAnnotation(add = true, tname = "completedFutureAllOf", type = "completedFutureAllOf", describe = "completedFutureAllOf")
    public void completedFutureAllOf() throws InterruptedException, ExecutionException {
        CompletableFuture<Boolean> userCF = CompletableFuture.completedFuture(userService.insert());
        userCF.get();
        CompletableFuture<Boolean> cartCF = CompletableFuture.supplyAsync(cartService::insert);
        CompletableFuture<Boolean> orderCF = CompletableFuture.supplyAsync(orderService::insert);
        CompletableFuture<Object> aof = CompletableFuture.anyOf(cartCF, orderCF);
        aof.get();
    }

    @UtimeAnnotation(add = true, tname = "anyOf", type = "anyOf", describe = "anyOf")
    public void anyOf() throws InterruptedException, ExecutionException {
        CompletableFuture<Boolean> userCF = CompletableFuture.completedFuture(userService.insert());
        userCF.get();
        CompletableFuture<Boolean> cartCF = CompletableFuture.supplyAsync(cartService::insert);
        CompletableFuture<Boolean> orderCF = CompletableFuture.supplyAsync(orderService::insert);
        CompletableFuture<Object> aof = CompletableFuture.anyOf(cartCF, orderCF);
        aof.get();
    }

    @UtimeAnnotation(add = true, tname = "allof", type = "allof", describe = "allof")
    public void allof() throws InterruptedException, ExecutionException {
        CompletableFuture<Boolean> userCF = CompletableFuture.supplyAsync(userService::insert);
        CompletableFuture<Boolean> cartCF = CompletableFuture.supplyAsync(cartService::insert);
        CompletableFuture<Boolean> orderCF = CompletableFuture.supplyAsync(orderService::insert);
        CompletableFuture<Void> allof = CompletableFuture.allOf(userCF, cartCF, orderCF);
        allof.get();
    }

    @UtimeAnnotation(add = true, tname = "supplyAsync", type = "supplyAsync", describe = "supplyAsync")
    public void supplyAsync() throws InterruptedException, ExecutionException {
        CompletableFuture<Boolean> userCF = CompletableFuture.supplyAsync(userService::insert);
        CompletableFuture<Boolean> cartCF = CompletableFuture.supplyAsync(cartService::insert);
        CompletableFuture<Boolean> orderCF = CompletableFuture.supplyAsync(orderService::insert);
        userCF.get();
        cartCF.get();
        orderCF.get();
    }
}
