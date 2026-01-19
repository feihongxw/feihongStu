package com.rj.stu.stuManagement.interceptor;



import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.QueryExecutionListener;
import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 统一拦截所有 SQL（包含 MyBatis 和 Hibernate），打印带参数的完整 SQL 信息。
 * 将参数值直接拼接到 SQL 语句中，输出可直接执行的完整 SQL。
 */
public class SqlLoggingListener implements QueryExecutionListener {

    private static final Logger log = LoggerFactory.getLogger("统一输出sql");

    @Override
    public void beforeQuery(ExecutionInfo execInfo, List<QueryInfo> queryInfoList) {
        // 在 after 中统一处理
    }

    @Override
    public void afterQuery(ExecutionInfo execInfo, List<QueryInfo> queryInfoList) {
        if (!log.isInfoEnabled()) {
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n========== SQL 执行开始 ==========\n");
        sb.append("数据源：").append(execInfo.getDataSourceName()).append("\n");
        sb.append("是否批量：").append(execInfo.isBatch()).append("\n");
        sb.append("执行时间：").append(execInfo.getElapsedTime()).append(" ms\n");
        sb.append("成功：").append(execInfo.getThrowable() == null).append("\n");

        int index = 1;
        for (QueryInfo queryInfo : queryInfoList) {
            sb.append("---- SQL #").append(index++).append(" ----\n");
            String originalSql = queryInfo.getQuery();
            sb.append("原始 SQL：").append(originalSql).append("\n");

            // 将参数拼接到 SQL 中
            String completeSql = buildCompleteSql(originalSql, queryInfo.getParametersList());
            sb.append("完整 SQL：").append(completeSql).append("\n");
        }

        if (execInfo.getThrowable() != null) {
            sb.append("异常：").append(execInfo.getThrowable().getMessage()).append("\n");
        }

        sb.append("========== SQL 执行结束 ==========\n");

        log.info(sb.toString());
    }

    /**
     * 将参数值拼接到 SQL 语句中，生成完整的可执行 SQL
     *
     * @param originalSql 原始 SQL（包含 ? 占位符）
     * @param parametersList 参数列表（可能有多个参数集，批量操作时）
     * @return 拼接后的完整 SQL
     */
    private String buildCompleteSql(String originalSql, List<List<ParameterSetOperation>> parametersList) {
        if (parametersList == null || parametersList.isEmpty()) {
            return originalSql;
        }

        // 如果是批量操作，为每个参数集生成一条 SQL
        if (parametersList.size() > 1) {
            List<String> sqlList = new ArrayList<>();
            for (List<ParameterSetOperation> params : parametersList) {
                sqlList.add(replaceParameters(originalSql, params));
            }
            return String.join(";\n", sqlList);
        }

        // 单个参数集，直接替换
        return replaceParameters(originalSql, parametersList.get(0));
    }

    /**
     * 替换 SQL 中的占位符为实际参数值
     *
     * @param sql 原始 SQL
     * @param parameters 参数列表
     * @return 替换后的 SQL
     */
    private String replaceParameters(String sql, List<ParameterSetOperation> parameters) {
        if (parameters == null || parameters.isEmpty()) {
            return sql;
        }

        // 提取所有参数值
        List<Object> paramValues = new ArrayList<>();
        for (ParameterSetOperation op : parameters) {
            Object value = extractParameterValue(op);
            paramValues.add(value);
        }

        // 替换 SQL 中的 ? 占位符
        StringBuilder result = new StringBuilder();
        int paramIndex = 0;
        char[] chars = sql.toCharArray();

        for (int i = 0; i < chars.length; i++) {
            if (chars[i] == '?' && paramIndex < paramValues.size()) {
                // 替换占位符为格式化的参数值
                result.append(formatParameterValue(paramValues.get(paramIndex)));
                paramIndex++;
            } else {
                result.append(chars[i]);
            }
        }

        return result.toString();
    }

    /**
     * 从 ParameterSetOperation 中提取参数值
     */
    private Object extractParameterValue(ParameterSetOperation op) {
        if (op == null || op.getArgs() == null || op.getArgs().length < 2) {
            return null;
        }
        return op.getArgs()[1];
    }

    /**
     * 格式化参数值为 SQL 字符串
     * - 字符串类型：加单引号，并转义单引号
     * - 数字类型：直接输出
     * - 日期时间类型：格式化为字符串并加单引号
     * - null：输出 NULL
     * - 布尔类型：转换为 0/1 或 true/false
     */
    private String formatParameterValue(Object value) {
        if (value == null) {
            return "NULL";
        }

        // 字符串类型
        if (value instanceof String) {
            String str = (String) value;
            // 转义单引号：' -> ''
            str = str.replace("'", "''");
            return "'" + str + "'";
        }

        // 数字类型（Integer, Long, Short, Byte, Double, Float, BigDecimal, BigInteger）
        if (value instanceof Number) {
            return value.toString();
        }

        // 日期时间类型
        if (value instanceof Timestamp) {
            Timestamp ts = (Timestamp) value;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return "'" + sdf.format(ts) + "'";
        }

        if (value instanceof Date) {
            Date date = (Date) value;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return "'" + sdf.format(date) + "'";
        }

        if (value instanceof Time) {
            Time time = (Time) value;
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
            return "'" + sdf.format(time) + "'";
        }

        if (value instanceof java.util.Date) {
            java.util.Date date = (java.util.Date) value;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return "'" + sdf.format(date) + "'";
        }

        // 布尔类型
        if (value instanceof Boolean) {
            Boolean bool = (Boolean) value;
            return bool ? "1" : "0";
        }

        // 字节数组（BLOB）
        if (value instanceof byte[]) {
            byte[] bytes = (byte[]) value;
            return "0x" + bytesToHex(bytes);
        }

        // 其他类型：转换为字符串并加引号
        String str = value.toString();
        str = str.replace("'", "''");
        return "'" + str + "'";
    }

    /**
     * 将字节数组转换为十六进制字符串
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
