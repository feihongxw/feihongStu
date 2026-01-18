package com.rj.stu.stuManagement.interceptor.hibernate;

import org.hibernate.EmptyInterceptor;
import org.hibernate.type.Type;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Hibernate SQL拦截器，记录所有执行的SQL语句及其参数
 */
public class SqlStatementInterceptor extends EmptyInterceptor {

    private static final long serialVersionUID = 1L;

    private final ThreadLocal<Boolean> inInterceptor = ThreadLocal.withInitial(() -> false);

    @Override
    public String onPrepareStatement(String sql) {
        if (inInterceptor.get()) {
            return sql;
        }

        try {
            inInterceptor.set(true);

            // 获取调用堆栈信息
            String caller = getCallerInfo();

            // 格式化输出SQL
            System.out.println("\n===== Hibernate SQL Interceptor =====");
            System.out.println("【调用位置】" + caller);
            System.out.println("【原始SQL】\n" + sql);

            return sql;
        } finally {
            inInterceptor.set(false);
        }
    }

    @Override
    public boolean onLoad(Object entity, Serializable id, Object[] state,
                          String[] propertyNames, Type[] types) {
        logEntityOperation("LOAD", entity, id);
        return super.onLoad(entity, id, state, propertyNames, types);
    }

    @Override
    public boolean onSave(Object entity, Serializable id, Object[] state,
                          String[] propertyNames, Type[] types) {
        logEntityOperation("SAVE", entity, id);
        return super.onSave(entity, id, state, propertyNames, types);
    }

    @Override
    public void onDelete(Object entity, Serializable id, Object[] state,
                         String[] propertyNames, Type[] types) {
        logEntityOperation("DELETE", entity, id);
        super.onDelete(entity, id, state, propertyNames, types);
    }

    private void logEntityOperation(String operation, Object entity, Serializable id) {
        if (inInterceptor.get()) {
            return;
        }

        try {
            inInterceptor.set(true);
            System.out.println("\n===== Hibernate Entity Operation =====");
            System.out.println("【操作类型】" + operation);
            System.out.println("【实体类型】" + entity.getClass().getName());
            System.out.println("【实体ID】" + id);
            System.out.println("【实体内容】" + entityToString(entity));
        } finally {
            inInterceptor.set(false);
        }
    }

    private String entityToString(Object obj) {
        if (obj == null) {
            return "null";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{");

        try {
            Field[] fields = obj.getClass().getDeclaredFields();
            boolean first = true;

            for (Field field : fields) {
                if (!first) {
                    sb.append(", ");
                }
                first = false;

                field.setAccessible(true);
                sb.append(field.getName()).append("=").append(field.get(obj));
            }
        } catch (Exception e) {
            return obj.toString();
        }

        sb.append("}");
        return sb.toString();
    }

    private String getCallerInfo() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();

        // 跳过Interceptor自身的调用堆栈
        return Arrays.stream(stackTrace)
                .filter(e -> !e.getClassName().contains(SqlStatementInterceptor.class.getName()))
                .filter(e -> !e.getClassName().contains(EmptyInterceptor.class.getName()))
                .filter(e -> !e.getClassName().contains("java.lang.Thread"))
                .findFirst()
                .map(e -> e.getClassName() + "." + e.getMethodName() + "(" + e.getFileName() + ":" + e.getLineNumber() + ")")
                .orElse("Unknown");
    }

}
