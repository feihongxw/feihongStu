package com.rj.stu.stuManagement.aspect;

import com.rj.stu.stuManagement.anontation.ClearCache;
import com.rj.stu.stuManagement.anontation.Log;
import com.rj.stu.stuManagement.entity.Logs;
import com.rj.stu.stuManagement.entity.Sqls;
import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.redis.RedisUtils;
import com.rj.stu.stuManagement.service.LogsInterface;
import com.rj.stu.stuManagement.service.SqlsInterface;
import com.rj.stu.stuManagement.service.StuInterface;
import com.rj.stu.stuManagement.utils.Utils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 添加日志
 */
@Aspect
@Component
public class LogsAop {
    @Autowired
    private SqlsInterface sqlsInterface;
    @Autowired
    private LogsInterface logsInterface;
    @Pointcut("@annotation(com.rj.stu.stuManagement.anontation.Log)")
    public void addLogs(){}
    @Around("addLogs()")
    public ModelAndView addLogs(ProceedingJoinPoint point) throws Throwable {
        Method method = ((MethodSignature) point.getSignature()).getMethod();
        Log log = method.getAnnotation(Log.class);
        Object proceed = null;
        //如果添加日志注解开启了
        if (log.add()) {
            ServletRequestAttributes sa= (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
            HttpServletRequest hr=sa.getRequest();
            HttpSession session = hr.getSession();
            Integer sno = Integer.valueOf(hr.getParameter(log.id()));
            String operator=(String)session.getAttribute("name");
            System.out.println("@Around：执行目标方法之前...");
            //访问目标方法的参数：
            Object[] args = point.getArgs();
            Logs logs=new Logs();
            logs.setTname(log.tname());
            logs.setTid(sno);
            logs.setDescribes(log.describe());
            logs.setStarttime(new Date());
            logs.setOperator(operator);
            logs.setType(log.type());
            logs.setClasspaths(method.toString());
            Long st=System.currentTimeMillis();

            //执行目标方法
            Object returnValue = point.proceed(args);

            //获取sql
            List<Sqls> list=sqlsInterface.selectByOperatorType(log.type(),operator);
            logs.setSqls(list.get(0).getSqldesc());
            System.out.println("----------------------------------------------------------------------------------"+list.get(0).getSqldesc());
            Long et=System.currentTimeMillis();
            System.out.println("@Around：执行目标方法之后...");
            logs.setEndtime(new Date());
            logs.setUsetime(et-st);
            logsInterface.add(logs);
            System.out.println("@Around：被织入的目标对象为：" + point.getTarget());

        }
        return new ModelAndView("redirect:/Display");
    }
}
