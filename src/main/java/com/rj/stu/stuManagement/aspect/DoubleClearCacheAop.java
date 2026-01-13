package com.rj.stu.stuManagement.aspect;

import com.rj.stu.stuManagement.anontation.ClearCache;
import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.redis.RedisUtils;
import com.rj.stu.stuManagement.service.SqlsInterface;
import com.rj.stu.stuManagement.service.StuInterface;
import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 更新时延时双删
 */
@Aspect
@Component
public class DoubleClearCacheAop {

    @Autowired
    private RedisUtils redisUtils;


    //声明一个用于延时的定时线程池代替线程sleep
    ScheduledExecutorService task = new ScheduledThreadPoolExecutor(10, new BasicThreadFactory.
            Builder().namingPattern("clearCache-schedule-pool-%d").build());
    @Pointcut("@annotation(com.rj.stu.stuManagement.anontation.ClearCache)")
    public void DoubleClear(){}
    @Around("DoubleClear()")
    public Object clearCacheAop(ProceedingJoinPoint proceeds) throws Throwable {
        Method method = ((MethodSignature) proceeds.getSignature()).getMethod();
        ClearCache annotation = method.getAnnotation(ClearCache.class);
        Object proceed = null;
        //如果清除注解开启了
        if (annotation.open()) {
            ServletRequestAttributes sa= (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest req=sa.getRequest();
            int sno=Integer.parseInt(req.getParameter("sno"));
                //执行清除缓存的动作
                String id="stu:"+sno;
                redisUtils.remove(id);
                //业务处理
                proceed = proceeds.proceed();
                //延时两秒后再删
                task.schedule(() -> {
                    redisUtils.remove(id);
                }, 2L, TimeUnit.SECONDS);
            } else {
                proceed = proceeds.proceed();
            }
        return proceed;
    }
}
