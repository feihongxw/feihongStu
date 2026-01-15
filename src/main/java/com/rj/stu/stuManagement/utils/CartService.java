package com.rj.stu.stuManagement.utils;

import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.springframework.stereotype.Component;

@Component
public class CartService{
    @UtimeAnnotation(tname = "CartService", type = "CartService", describe = "CartService")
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
