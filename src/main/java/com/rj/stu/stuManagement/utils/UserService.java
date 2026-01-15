package com.rj.stu.stuManagement.utils;

import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.springframework.stereotype.Component;

@Component
public class UserService{
    @UtimeAnnotation(tname = "UserService", type = "UserService", describe = "UserService")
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
