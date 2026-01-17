package com.rj.stu.stuManagement.interceptor;
import com.rj.stu.stuManagement.utils.SqlsUtils;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.apache.ibatis.session.ResultHandler;
import org.springframework.stereotype.Component;
import java.sql.Statement;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.Configuration;

@Intercepts({
        @Signature(type = StatementHandler.class, method = "query", args = {Statement.class, ResultHandler.class}),
        @Signature(type = StatementHandler.class, method = "update", args = {Statement.class})
})
@Component
public class SqlsInterceptor4All implements Interceptor {

    // 匹配问号的正则，避免错误替换
    private static final Pattern QUESTION_MARK_PATTERN = Pattern.compile("\\?");

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        BoundSql boundSql = statementHandler.getBoundSql();

        try {
            MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
            Configuration configuration = (Configuration) metaObject.getValue("delegate.configuration");

            String completeSql = getSafeCompleteSql(boundSql, configuration);
            logSQL(completeSql);

        } catch (Exception e) {
            // 确保即使记录SQL失败也不影响主流程
            System.err.println("SQL日志记录失败: " + e.getMessage());
        }

        return invocation.proceed();
    }

    /**
     * 安全获取完整SQL（修复原No group 2错误）
     */
    private String getSafeCompleteSql(BoundSql boundSql, Configuration configuration) {
        String sql = boundSql.getSql();
        List<ParameterMapping> parameterMappings = boundSql.getParameterMappings();
        Object parameterObject = boundSql.getParameterObject();

        if (parameterMappings == null || parameterMappings.isEmpty()) {
            return sql;
        }

        // 改用StringBuilder避免多次创建字符串
        StringBuilder sqlBuilder = new StringBuilder();
        Matcher matcher = QUESTION_MARK_PATTERN.matcher(sql);
        int paramIndex = 0;

        while (matcher.find()) {
            if (paramIndex >= parameterMappings.size()) {
                throw new IllegalStateException("参数个数与占位符不匹配");
            }

            ParameterMapping mapping = parameterMappings.get(paramIndex++);
            Object value = getParameterValue(mapping, boundSql, parameterObject, configuration);

            // 替换问号为实际参数值
            matcher.appendReplacement(sqlBuilder, formatParameterValue(value));
        }
        matcher.appendTail(sqlBuilder);

        return sqlBuilder.toString();
    }

    /**
     * 安全获取参数值
     */
    private Object getParameterValue(ParameterMapping mapping,
                                     BoundSql boundSql,
                                     Object parameterObject,
                                     Configuration configuration) {
        String property = mapping.getProperty();

        // 先检查附加参数
        if (boundSql.hasAdditionalParameter(property)) {
            return boundSql.getAdditionalParameter(property);
        }

        // 常规参数处理
        if (parameterObject == null) {
            return null;
        }

        MetaObject metaObject = configuration.newMetaObject(parameterObject);
        return metaObject.getValue(property);
    }

    /**
     * 安全格式化参数值
     */
    private String formatParameterValue(Object value) {
        if (value == null) {
            return "NULL";
        }

        // 特殊字符转义
        if (value instanceof String) {
            return "'" + ((String) value).replace("'", "''") + "'";
        }
        if (value instanceof Character) {
            return "'" + value + "'";
        }

        return value.toString();
    }

    /**
     * 日志记录（生产环境应替换为Logger）
     */
    private void logSQL(String sql) {
        System.out.println("[SQL Executed] " + sql);
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }
}
