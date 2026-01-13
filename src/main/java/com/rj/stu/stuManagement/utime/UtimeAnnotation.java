package com.rj.stu.stuManagement.utime;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Documented
@Target(ElementType.METHOD)
public @interface UtimeAnnotation {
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
     * insert、update、delete、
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
