package com.rj.stu.stuManagement.test;


import org.junit.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


/**
 * 测试@
 * 碰到过三种情况导致@Value获取不到配置值
 *
 * 变量被关键字static修饰；若使用了可使用set注入:如下1
 * 类没有使用@Component及其衍生标签修饰
 * 在Bean初始化时构造方法中引用被@Value修饰的变量
 *
 * */
@Component
public class JDBC2Utils {

    public  static String user ;
    private    String pwd ;
    //1

    public void setUser(String user) {
        this.user = user;
    }
    @Test
    public void TestUser(){
        System.out.println(user);
    }
    @Test
    public void TestPwd(){
        System.out.println(pwd);
    }

}
