package com.rj.stu.stuManagement.hibernateInspector;

import org.hibernate.EmptyInterceptor;


import org.hibernate.type.Type;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class ParameterBinderInterceptor extends EmptyInterceptor {
    private static final Logger logger = LoggerFactory.getLogger(ParameterBinderInterceptor.class);

    // 使用ThreadLocal存储当前线程的参数
    private static final ThreadLocal<Map<Integer, Object>> currentParameters = new ThreadLocal<>();

    @Override
    public String onPrepareStatement(String sql) {
        Map<Integer, Object> params = currentParameters.get();
        if (params != null) {
            logger.info("SQL: {} \nParams: {}", sql, params);
            currentParameters.remove(); // 清除当前线程数据
        }
        return sql;
    }

    @Override
    public boolean onSave(Object entity, Serializable id, Object[] state, String[] propertyNames, org.hibernate.type.Type[] types) {
        recordParameters(state);
        return false;
    }

    @Override
    public boolean onFlushDirty(Object entity, Serializable id, Object[] currentState, Object[] previousState, String[] propertyNames, org.hibernate.type.Type[] types) {
        recordParameters(currentState);
        return false;
    }


    @Override
    public void onDelete(Object entity, Serializable id, Object[] state, String[] propertyNames, Type[] types) {
        recordParameters(state);
    }


    private void recordParameters(Object[] parameterValues) {
        if (parameterValues != null) {
            Map<Integer, Object> params = new HashMap<>();
            for (int i = 0; i < parameterValues.length; i++) {
                params.put(i, parameterValues[i]);
            }
            currentParameters.set(params);
        }
    }

    private String formatSqlWithParameters(String sql, Map<Integer, Object> params) {
        StringBuilder formattedSql = new StringBuilder(sql);

        params.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getKey(), e1.getKey()))
                .forEach(entry -> {
                    int paramIndex = entry.getKey();
                    Object paramValue = entry.getValue();

                    String escapedValue = paramValue != null
                            ? paramValue.toString().replace("'", "''")
                            : "NULL";

                    int pos = findParameterPosition(formattedSql, paramIndex);
                    if (pos != -1) {
                        formattedSql.replace(pos, pos + 1, "'" + escapedValue + "'");
                    }
                });

        return formattedSql.toString();
    }

    private int findParameterPosition(StringBuilder sql, int paramIndex) {
        int count = 0;
        for (int i = 0; i < sql.length(); i++) {
            if (sql.charAt(i) == '?') {
                if (count == paramIndex) {
                    return i;
                }
                count++;
            }
        }
        return -1;
    }

    // 提供给StatementInspector使用的方法
    public static void bindParameter(int position, Object value) {
        Map<Integer, Object> params = currentParameters.get();
        if (params == null) {
            params = new HashMap<>();
            currentParameters.set(params);
        }
        params.put(position, value);
    }
}


