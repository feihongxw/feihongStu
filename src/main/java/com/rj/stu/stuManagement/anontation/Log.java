package com.rj.stu.stuManagement.anontation;

import com.rj.stu.stuManagement.utils.Utils;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Documented
@Target(ElementType.METHOD)
public @interface Log {
    /**
     * 开启注解
     *
     * @return
     */
    boolean add() default true;


    /**
     * 操作的表名
     *
     * @return
     */
    String tname();


    /**
     * 操作表对应的主键
     *
     * @return
     */
    String id();

    /**
     * 日志类型，insert、update、delete、
     *
     * @return
     */
    String type();



    /**
     * 描述
     *
     * @return
     */
    String describe();


}
