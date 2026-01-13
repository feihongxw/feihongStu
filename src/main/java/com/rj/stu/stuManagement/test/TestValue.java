package com.rj.stu.stuManagement.test;

import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.redis.RedisUtils;
import com.rj.stu.stuManagement.service.StuInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 测试@
 * 碰到过三种情况导致@Value获取不到配置值
 * <p>
 * 变量被关键字static修饰；若使用了可使用set注入:如下1
 * 类没有使用@Component及其衍生标签修饰
 * 在Bean初始化时构造方法中引用被@Value修饰的变量
 */
@Component
public class TestValue {
    @Autowired
    private StuInterface stuInterface;
    @Autowired
    private RedisUtils redisUtils;


    public static String user;
    @Value("${spring.datasource.password}")
    private String pwd;
    //1

    @Value("${spring.datasource.username}")
    public void setUser(String user) {
        this.user = user;
    }

    @PostConstruct // 构造函数之后执行
    public void init() {
        System.out.println("容器启动后执行");
        test1();
        test2();
        new TestValue();

    }

    public void test1() {
        System.out.println("user==========" + user);
    }

    public void test2() {
        System.out.println(pwd);
    }

    public TestValue() {
        System.out.println("pwd=========" + pwd);
    }


}
