package com.rj.stu.stuManagement.anontation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CaptureSql {
    String value() default "";
}