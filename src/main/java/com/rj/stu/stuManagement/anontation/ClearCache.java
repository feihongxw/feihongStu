package com.rj.stu.stuManagement.anontation;

import java.lang.annotation.*;


/**
 * 延时双删
 */
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Target(ElementType.METHOD)
public @interface ClearCache {
    boolean open() default true;
    String id();
}
