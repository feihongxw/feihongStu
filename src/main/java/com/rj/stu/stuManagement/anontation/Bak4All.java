package com.rj.stu.stuManagement.anontation;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Documented
@Target(ElementType.METHOD)
public @interface Bak4All {
    /**
     * 备份表名
     * @return
     */
    String tname();

    /**
     * 备份表的主键名称
     * @return
     */
    String keyid();

    /**
     * 备份类型：delete，update
     * @return
     */
    String type();

    /**
     * 对应备份表而言bakall表要插入的字段（）
     * @return
     */
    String insertValus();

    /**
     * bakall与备份表字段对应关系
     * @return
     */
    String dygx();

}
