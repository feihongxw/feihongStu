package com.rj.stu.stuManagement.anontation;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Documented
@Target(ElementType.METHOD)
public @interface Bak4Student {
    boolean add() default true;
    String type();
}
