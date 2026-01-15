package com.rj.stu.stuManagement.utils;

import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.springframework.stereotype.Component;

@Component
public class OrderService{

    @UtimeAnnotation(tname = "OrderService", type = "OrderService", describe = "OrderService")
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