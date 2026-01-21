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
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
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
        long startTimei = System.currentTimeMillis();
        Utils.InsertUpdateDelete(sql, map);
        long endTimei = System.currentTimeMillis();
         String allSql=buildRawSQL(sql,map);
        insertSqlLog(startTimei,endTimei,(endTimei-startTimei),allSql,"ustiem","admin");

        return obj;

    }

    private void insertSqlLog(long startMillis, long endMillis, long elapsed, String completeSql, String tableName, String operator) throws SQLException {
        String sql = "INSERT INTO t_sql_log (start_time, end_time, elapsed_ms, sql_text, table_name, operator,stype) VALUES (?, ?, ?, ?, ?, ?, ?)";
        ConcurrentHashMap<Integer, Object> map = new ConcurrentHashMap<>();
        map.put(1,new Timestamp(startMillis));
        map.put(2,new Timestamp(endMillis));
        map.put(3,elapsed);
        map.put(4,completeSql);
        map.put(5,tableName);
        map.put(6,operator);
        String stype="";
        if(completeSql.toLowerCase().contains(Utils.TYPESELECT)){
            stype=Utils.TYPESELECT;
        }else if(completeSql.toLowerCase().contains(Utils.TYPEDEL)){
            stype=Utils.TYPEDEL;
        }else if(completeSql.toLowerCase().contains(Utils.TYPEINSERT)){
            stype=Utils.TYPEINSERT;
        }else if(completeSql.toLowerCase().contains(Utils.TYPEUPDATE)){
            stype=Utils.TYPEUPDATE;
        }
        map.put(7,stype);
        Utils.InsertUpdateDelete(sql, map);
    }
    private String buildRawSQL(String sql, ConcurrentHashMap<Integer, Object> map) {
        List<Object> paramValues = new ArrayList<>();
        for (Map.Entry<Integer, Object> entry : map.entrySet()) {
            Object value = entry.getValue();
            paramValues.add(value);

        }



        // 逐个替换 ?（简单实现：假设 SQL 中 ? 不出现在字符串字面量里）
        StringBuilder result = new StringBuilder();
        int paramIndex = 0;
        char[] chars = sql.toCharArray();
        for (char c : chars) {
            if (c == '?' && paramIndex < paramValues.size()) {
                result.append(formatParameterValue(paramValues.get(paramIndex)));
                paramIndex++;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
    private String formatParameterValue(Object value) {
        if (value == null) {
            return "NULL";
        }

        if (value instanceof String) {
            String str = ((String) value).replace("'", "''");
            return "'" + str + "'";
        }

        if (value instanceof Number) {
            return value.toString();
        }

        if (value instanceof Timestamp) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return "'" + sdf.format((Timestamp) value) + "'";
        }

        if (value instanceof java.sql.Date) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return "'" + sdf.format((java.sql.Date) value) + "'";
        }

        if (value instanceof Time) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
            return "'" + sdf.format((Time) value) + "'";
        }

        if (value instanceof java.util.Date) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return "'" + sdf.format((java.util.Date) value) + "'";
        }

        if (value instanceof Boolean) {
            return ((Boolean) value) ? "1" : "0";
        }

        if (value instanceof byte[]) {
            return "0x" + bytesToHex((byte[]) value);
        }

        String str = value.toString().replace("'", "''");
        return "'" + str + "'";
    }
    private String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

}