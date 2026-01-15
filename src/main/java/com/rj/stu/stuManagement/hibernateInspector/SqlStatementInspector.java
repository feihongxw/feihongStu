package com.rj.stu.stuManagement.hibernateInspector;

import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Map;

public class SqlStatementInspector implements StatementInspector {
    private static final Logger logger = LoggerFactory.getLogger(SqlStatementInspector.class);

    // 使用ThreadLocal存储当前线程的参数
    private static final ThreadLocal<Map<Integer, Object>> currentParameters = new ThreadLocal<>();

    @Override
    public String inspect(String sql) {
        Map<Integer, Object> params = currentParameters.get();

        if (params != null && !params.isEmpty()) {
            String formattedSql = formatSqlWithParameters(sql, params);
            logger.debug("Executing SQL: {}", formattedSql);

            // 清除当前线程的参数，避免内存泄漏
            currentParameters.remove();
        } else {
            logger.debug("Executing SQL: {}", sql);
        }

        return sql; // 返回原始SQL不做修改
    }

    // 格式化SQL语句，将参数替换为实际值
    private String formatSqlWithParameters(String sql, Map<Integer, Object> params) {
        StringBuilder formattedSql = new StringBuilder(sql);

        // 反向遍历避免替换时索引变化的问题
        params.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getKey(), e1.getKey()))
                .forEach(entry -> {
                    int paramIndex = entry.getKey();
                    Object paramValue = entry.getValue();

                    // 转义单引号防止SQL注入
                    String escapedValue = paramValue != null
                            ? paramValue.toString().replace("'", "''")
                            : "NULL";

                    // 替换占位符
                    int pos = findParameterPosition(formattedSql, paramIndex);
                    if (pos != -1) {
                        formattedSql.replace(pos, pos + 1, "'" + escapedValue + "'");
                    }
                });

        return formattedSql.toString();
    }

    // 查找第n个参数占位符的位置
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

    // 供外部调用的方法，记录参数
    public static void bindParameter(int position, Object value) {
        Map<Integer, Object> params = currentParameters.get();
        if (params == null) {
            params = new HashMap<>();
            currentParameters.set(params);
        }
        params.put(position, value);
    }
}
