package com.rj.stu.stuManagement.aspect;

import com.rj.stu.stuManagement.anontation.Bak4All;
import com.rj.stu.stuManagement.anontation.Bak4Student;
import com.rj.stu.stuManagement.entity.BakAll;
import com.rj.stu.stuManagement.service.BakAllInterface;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 备份一个表通用aop
 */
@Aspect
@Component
public class BakAllAop {
    @Autowired
    private BakAllInterface bakAllInterface;

    @Pointcut("@annotation(com.rj.stu.stuManagement.anontation.Bak4All)")

    public void PointCut() {
    }

    @Before("PointCut()")
    public void bak(JoinPoint joinPoint) {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Bak4All bak4All = method.getAnnotation(Bak4All.class);
        ServletRequestAttributes sa = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest req = sa.getRequest();
        int id = Integer.parseInt(req.getParameter(bak4All.keyid()));
        Map<String,String> map=new HashMap<>();
        map.put(BakAll.BAK_PARA_TNAME,bak4All.tname());
        map.put(BakAll.BAK_PARA_TYPE,bak4All.type());
        map.put(BakAll.BAK_PARA_KEYID,bak4All.keyid());
        map.put(BakAll.BAK_PARA_INSERTVALUES,bak4All.insertValus());
        map.put(BakAll.BAK_PARA_ID,id+"");
        map.put(BakAll.BAK_PARA_20,bak4All.dygx());
        bakAllInterface.add(map);
    }

}
