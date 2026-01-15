package com.rj.stu.stuManagement.aspect;

import com.rj.stu.stuManagement.anontation.Log;
import com.rj.stu.stuManagement.entity.Logs;
import com.rj.stu.stuManagement.entity.Sqls;
import com.rj.stu.stuManagement.utils.Utils;
import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import com.rj.stu.stuManagement.utime.UtimeEntity;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
@Aspect
@Component
public class UtimeAop {
    @Pointcut("@annotation(com.rj.stu.stuManagement.utime.UtimeAnnotation)")
    public void addLogs() {
    }

    @Around("addLogs()")
    public Object addLogs(ProceedingJoinPoint point) throws Throwable {
        Method method = ((MethodSignature) point.getSignature()).getMethod();
        UtimeAnnotation log = method.getAnnotation(UtimeAnnotation.class);
        String tableName=log.tname();
        // 1. 获取方法名称
        String invokeMethod=point.getSignature().getName();
        // 2. 获取方法的全限定名（类名+方法名）
        String methodFullName = point.getSignature().getDeclaringTypeName() + "." + invokeMethod;
        // 3. 获取方法的参数类型列表
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method methods = signature.getMethod();
        Class<?>[] parameterTypes = methods.getParameterTypes();

        // 4. 获取方法的参数名（需要编译器保留参数名，即编译时加 `-parameters`）
        String[] parameterNames = signature.getParameterNames();

        // 5. 获取方法的参数值（运行时传递的真实数据）
        Object[] args = point.getArgs();
        if(invokeMethod.equals("exportExcel")&&!args[0].equals(Utils.TABLENAME_EXCEL_DATA)){
            tableName= args[0].toString();
        }
        String describe=methods.toString();
        String value="";
        if(args.length>0){
            describe=describe+"参数值:";
            for (int i=0;i<args.length;i++){
                value+=","+args[i];
            }
            describe=describe+value.substring(1,value.length());
            //describe = describe.substring(0, Math.min(describe.length(), 200));
        }
        ConcurrentHashMap<Integer, Object> map = new ConcurrentHashMap<>();
        long startTime = System.currentTimeMillis();
        java.util.Date utilDate = new java.util.Date();
        java.sql.Timestamp timestamp = new java.sql.Timestamp(utilDate.getTime());
        map.put(5,timestamp);
        //方法执行完成
        Object obj=point.proceed();
        Long et = System.currentTimeMillis();
        String sql = "INSERT INTO ustiem (utype,utab, udescribe,ucontent,umodifytime,uendtime,usehs) VALUES (?,?,?,?,?,?,?)";
        map.put(1, log.type());
        map.put(2, tableName);
        map.put(3, "4"+log.describe());
        map.put(4, describe);
        java.util.Date utilDatee = new java.util.Date();
        map.put(6,new java.sql.Timestamp(utilDatee.getTime()));
        map.put(7, (int) (et - startTime));
        Utils.InsertUpdateDelete(sql, map);
        Utils.getColumn(log.tname());

        return obj;

    }
}