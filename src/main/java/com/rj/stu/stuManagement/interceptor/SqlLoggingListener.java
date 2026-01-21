package com.rj.stu.stuManagement.interceptor;

import com.rj.stu.stuManagement.utils.Utils;
import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.QueryExecutionListener;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.sql.DataSource;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 统一拦截所有 SQL（包含 MyBatis 和 Hibernate）。
 * - 打印“参数已拼接”的完整 SQL
 * - 保存到表 t_sql_log（开始时间、结束时间、耗时ms、sql文本）
 */
public class SqlLoggingListener implements QueryExecutionListener {

    private static final Logger log = LoggerFactory.getLogger("com.example.demo.sql");
    private static final ThreadLocal<Boolean> IGNORE = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<String> CURRENT_OPERATOR = new ThreadLocal<>();

    // SQL 表名提取的正则表达式
    private static final Pattern TABLE_NAME_PATTERN = Pattern.compile(
            "(?i)(?:FROM|INTO|UPDATE|JOIN)\\s+([`\"]?)(\\w+)\\1",
            Pattern.CASE_INSENSITIVE | Pattern.MULTILINE
    );

    public SqlLoggingListener() {

    }

    @Override
    public void beforeQuery(ExecutionInfo execInfo, List<QueryInfo> queryInfoList) {
        // 在 after 中统一处理
    }

    @Override
    public void afterQuery(ExecutionInfo execInfo, List<QueryInfo> queryInfoList) {
        if (IGNORE.get()) {
            return;
        }

        if (!log.isInfoEnabled()) {
            return;
        }

        long endMillis = System.currentTimeMillis();
        long elapsed = execInfo.getElapsedTime();
        long startMillis = endMillis - elapsed;

        StringBuilder sb = new StringBuilder();
        sb.append("\n========== SQL 执行开始 ==========\n");
        sb.append("数据源：").append(execInfo.getDataSourceName()).append("\n");
        sb.append("是否批量：").append(execInfo.isBatch()).append("\n");
        sb.append("执行时间：").append(elapsed).append(" ms\n");
        sb.append("成功：").append(execInfo.getThrowable() == null).append("\n");

        int index = 1;
        for (QueryInfo queryInfo : queryInfoList) {
            sb.append("---- SQL #").append(index++).append(" ----\n");
            String originalSql = queryInfo.getQuery();
            sb.append("原始 SQL：").append(originalSql).append("\n");

            String completeSql = buildCompleteSql(originalSql, queryInfo.getParametersList());
            sb.append("完整 SQL：").append(completeSql).append("\n");

            // 提取表名和操作人
            String tableName = extractTableName(originalSql);
            String operator = getCurrentOperator();

            persistSqlLog(startMillis, endMillis, elapsed, completeSql, tableName, operator);
        }

        if (execInfo.getThrowable() != null) {
            sb.append("异常：").append(execInfo.getThrowable().getMessage()).append("\n");
        }

        sb.append("========== SQL 执行结束 ==========\n");
        log.info(sb.toString());
    }

    private void persistSqlLog(long startMillis, long endMillis, long elapsed, String completeSql, String tableName, String operator) {
        try {
            IGNORE.set(true); // 防止写日志再被拦截形成递归
            insertSqlLog(startMillis, endMillis, elapsed, completeSql, tableName, operator);
        } catch (Exception e) {
            // 避免因写库失败影响主业务，仅记录日志
            log.warn("保存 SQL 日志失败: {}", e.getMessage());
        } finally {
            IGNORE.remove();
        }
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

        // 批量：每个参数集生成一条 SQL
        if (parametersList.size() > 1) {
            List<String> sqlList = new ArrayList<>();
            for (List<ParameterSetOperation> params : parametersList) {
                sqlList.add(replaceParameters(originalSql, params));
            }
            return String.join(";\n", sqlList);
        }

        return replaceParameters(originalSql, parametersList.get(0));
    }

    private String replaceParameters(String sql, List<ParameterSetOperation> parameters) {
        if (parameters == null || parameters.isEmpty()) {
            return sql;
        }

        List<Object> paramValues = new ArrayList<>();
        for (ParameterSetOperation op : parameters) {
            paramValues.add(extractParameterValue(op));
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

    private Object extractParameterValue(ParameterSetOperation op) {
        if (op == null || op.getArgs() == null || op.getArgs().length < 2) {
            return null;
        }
        return op.getArgs()[1];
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

        if (value instanceof Date) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return "'" + sdf.format((Date) value) + "'";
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

    /**
     * 从 SQL 语句中提取表名
     * 支持 SELECT FROM、INSERT INTO、UPDATE、DELETE FROM、JOIN 等语句
     */
    private String extractTableName(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return null;
        }

        // 移除注释和多余空格
        String cleanSql = sql.replaceAll("--.*", "")
                .replaceAll("/\\*.*?\\*/", "")
                .replaceAll("\\s+", " ")
                .trim();

        Matcher matcher = TABLE_NAME_PATTERN.matcher(cleanSql);
        if (matcher.find()) {
            String tableName = matcher.group(2);
            // 如果表名包含数据库前缀（如 db.table），只取表名部分
            if (tableName.contains(".")) {
                tableName = tableName.substring(tableName.lastIndexOf(".") + 1);
            }
            return tableName;
        }

        return null;
    }

    /**
     * 获取当前操作人
     * 优先级：ThreadLocal > Spring Security > 默认值
     */
    private String getCurrentOperator() {
        // 1. 优先从 ThreadLocal 获取（可通过拦截器或工具类设置）
        String operator = CURRENT_OPERATOR.get();
        if (operator != null && !operator.isEmpty()) {
            return operator;
        }

        // 2. 尝试从 Spring Security 获取（用反射，避免项目未引入 spring-security 时导致类加载失败）
        String fromSecurity = tryGetOperatorFromSpringSecurity();
        if (fromSecurity != null && !fromSecurity.isEmpty()) {
            return fromSecurity;
        }

        // 3. 默认值
        return "SYSTEM";
    }

    private String tryGetOperatorFromSpringSecurity() {
        try {
            Class<?> holderClz = Class.forName("org.springframework.security.core.context.SecurityContextHolder");
            Object context = holderClz.getMethod("getContext").invoke(null);
            if (context == null) {
                return null;
            }
            Object authentication = context.getClass().getMethod("getAuthentication").invoke(context);
            if (authentication == null) {
                return null;
            }
            Object principal = authentication.getClass().getMethod("getPrincipal").invoke(authentication);
            if (principal == null) {
                return null;
            }

            if (principal instanceof String) {
                return (String) principal;
            }

            // 常见：UserDetails#getUsername()
            try {
                Object username = principal.getClass().getMethod("getUsername").invoke(principal);
                return username == null ? null : username.toString();
            } catch (Exception ignored) {
                // ignore
            }

            return principal.toString();
        } catch (ClassNotFoundException e) {
            // 没引 spring-security，直接忽略
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 设置当前线程的操作人（供外部调用，如拦截器或工具类）
     */
    public static void setCurrentOperator(String operator) {
        if (operator != null && !operator.isEmpty()) {
            CURRENT_OPERATOR.set(operator);
        }
    }

    /**
     * 清除当前线程的操作人
     */
    public static void clearCurrentOperator() {
        CURRENT_OPERATOR.remove();
    }
}

