package com.rj.stu.stuManagement.aspect;

import com.rj.stu.stuManagement.anontation.Bak4Student;
import com.rj.stu.stuManagement.service.StuBakInterface;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.*;

/**
 * 在删除和更新时备份Student数据
 */
@Aspect
@Component
public class Bak4StudentAop {
    @Autowired
    private StuBakInterface stuBakInterface;
    @Pointcut("@annotation(com.rj.stu.stuManagement.anontation.Bak4Student)")

    public void PointCut(){}
    @Before("PointCut()")
    public void bak(JoinPoint joinPoint){
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Bak4Student bak4Student  = method.getAnnotation(Bak4Student.class);
        if (bak4Student.add()) {
            ServletRequestAttributes sa= (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
            HttpServletRequest req=sa.getRequest();
            int sno=Integer.parseInt(req.getParameter("sno"));
            List<Map<String,String>> list=new ArrayList<>();
            Map<String,String> map =new HashMap<>();
            map.put("sno",sno+"");
            list.add(map);
            stuBakInterface.add(bak4Student.type(),list);
        }
    }

}
