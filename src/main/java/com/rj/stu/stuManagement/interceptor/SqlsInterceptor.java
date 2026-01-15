package com.rj.stu.stuManagement.interceptor;

import com.rj.stu.stuManagement.utils.SqlsUtils;
import org.apache.ibatis.executor.statement.RoutingStatementHandler;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.javassist.tools.reflect.Metaobject;
import org.apache.ibatis.logging.jdbc.PreparedStatementLogger;
import org.apache.ibatis.logging.jdbc.StatementLogger;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.apache.ibatis.session.ResultHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.PreparedStatement;
import java.sql.Statement;

@Intercepts(value = {
        @Signature(type = StatementHandler.class, method = "query", args = {Statement.class, ResultHandler.class}),
        @Signature(type = StatementHandler.class, method = "update", args = Statement.class)

})
@Component
public class SqlsInterceptor implements Interceptor {
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object  result=invocation.proceed();

        try{
            String sql="";
            Statement statement=(Statement) invocation.getArgs()[0];
            if (Proxy.isProxyClass(statement.getClass())){
                MetaObject metaobject= SystemMetaObject.forObject(statement);
                Object h=metaobject.getValue("h");
                if (h instanceof StatementLogger){
                    RoutingStatementHandler rsh=(RoutingStatementHandler) invocation.getTarget();
                    sql=rsh.getBoundSql().getSql();

                }else {
                    PreparedStatementLogger psl=(PreparedStatementLogger) h;
                    sql=psl.getPreparedStatement().toString();
                }
            }else {
                sql=statement.toString();
            }
            ServletRequestAttributes sa= (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if(sa!=null){
                HttpServletRequest hr=sa.getRequest();
                HttpSession session = hr.getSession();
                String operator=(String) session.getAttribute("name");
                //SqlsUtils.sqlsUtils.add(sql,operator);
//            System.out.println("======================"+sql);
            }

        }catch (Exception e){
            e.printStackTrace();
        }
        return result;
    }
}