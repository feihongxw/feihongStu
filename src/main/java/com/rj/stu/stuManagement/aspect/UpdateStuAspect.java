package com.rj.stu.stuManagement.aspect;

import com.rj.stu.stuManagement.entity.Logs;
import com.rj.stu.stuManagement.entity.Sqls;
import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.entity.StudentBak;
import com.rj.stu.stuManagement.service.LogsInterface;
import com.rj.stu.stuManagement.service.SqlsInterface;
import com.rj.stu.stuManagement.service.StuBakInterface;
import com.rj.stu.stuManagement.utils.Utils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;

/**
 * 更新操作有以下动作：
 *              1、备份数据（更新前的，@Bedore方法里的）
 *              2、记录操作日志
 * 已使用注解方式完成
 */
//@Aspect
//@Component
@Deprecated
public class UpdateStuAspect {
    @Autowired
    private StuBakInterface stuBakInterface;
    @Autowired
    private SqlsInterface sqlsInterface;

    @Autowired
    private LogsInterface logsInterface;

    @Pointcut("execution(* com.rj.stu.stuManagement.controller.StuController.update(..))")
    public void PointCut(){}
    @Before("PointCut()")
    public void bak(JoinPoint joinPoint){
        Map<String,String> allParas =new HashMap<>();
//        Objects[] parasValus= (Objects[]) joinPoint.getArgs();
//        String[] parasNames=((CodeSignature)joinPoint.getSignature()).getParameterNames();
        ServletRequestAttributes sa= (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
        HttpServletRequest req=sa.getRequest();
        int sno=Integer.parseInt(req.getParameter("sno"));
        List<Map<String,String>> list=new ArrayList<>();
        Map<String,String> map =new HashMap<>();
        map.put("sno",sno+"");
        list.add(map);
        stuBakInterface.add(StudentBak.BAKTYPE_UPDATE,list);

    }
    @Around("PointCut()")
    public ModelAndView process(ProceedingJoinPoint point) throws Throwable {
        ServletRequestAttributes sa= (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
        HttpServletRequest hr=sa.getRequest();
        HttpSession session = hr.getSession();
        String operator=(String)session.getAttribute("name");
        System.out.println("@Around：执行目标方法之前...");
        //访问目标方法的参数：
        Object[] args = point.getArgs();
        Signature signature=point.getSignature();
        System.out.println(signature.getName());
        System.out.println(signature.getDeclaringTypeName());
        Logs logs=new Logs();
        if (args != null && args.length > 0 ) {
            if(args[0] instanceof Student){
                Student student=(Student) args[0];
                logs.setTname(Utils.TABLENAME_STU);
                logs.setTid(student.getSno());
                logs.setDescribes("更新Student");
                logs.setStarttime(new Date());
                logs.setOperator(operator);
                logs.setType(Utils.TYPEUPDATE);
                logs.setClasspaths("com.rj.stu.stuManagement.controller.StuController.update(Student)");
            }
        }
        Long st=System.currentTimeMillis();


        //执行目标方法
        Object returnValue = point.proceed(args);

        //获取sql
        List<Sqls> list=sqlsInterface.selectByOperatorType(Utils.TYPEUPDATE,operator);
        logs.setSqls(list.get(0).getSqldesc());
        Long et=System.currentTimeMillis();
        System.out.println("@Around：执行目标方法之后...");
        logs.setEndtime(new Date());
        logs.setUsetime(et-st);
        logsInterface.add(logs);
        System.out.println("@Around：被织入的目标对象为：" + point.getTarget());
        return new ModelAndView("redirect:/Display");
    }


}
