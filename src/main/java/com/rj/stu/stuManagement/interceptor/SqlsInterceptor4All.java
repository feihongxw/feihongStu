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

import org.apache.ibatis.plugin.*;
import org.apache.ibatis.session.Configuration;

@Intercepts({
        @Signature(type = StatementHandler.class, method = "query", args = {Statement.class, ResultHandler.class}),
        @Signature(type = StatementHandler.class, method = "update", args = {Statement.class})
})
@Component
public class SqlsInterceptor4All implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        BoundSql boundSql = statementHandler.getBoundSql();

        // ✅ 关键修正：通过 MetaObject 获取 Configuration
        MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
        Configuration configuration = (Configuration) metaObject.getValue("delegate.configuration");

        // 获取带参数的 SQL
        String completeSql = getCompleteSql(boundSql, configuration);

        // 记录 SQL（可选）
        logSQL(completeSql);
       // SqlsUtils.sqlsUtils.add(completeSql,"");

        return invocation.proceed();
    }

    /**
     * 替换 SQL 中的 `?` 为实际参数
     */
    private String getCompleteSql(BoundSql boundSql, Configuration configuration) {
        String sql = boundSql.getSql();
        List<ParameterMapping> mappings = boundSql.getParameterMappings();
        Object parameterObject = boundSql.getParameterObject();

        if (mappings == null || mappings.isEmpty()) {
            return sql;
        }

        MetaObject paramMetaObject = configuration.newMetaObject(parameterObject);

        for (ParameterMapping mapping : mappings) {
            String property = mapping.getProperty();
            Object value;

            if (boundSql.hasAdditionalParameter(property)) {
                value = boundSql.getAdditionalParameter(property);
            } else {
                value = paramMetaObject.getValue(property);
            }

            sql = sql.replaceFirst("\\?", formatParameter(value));
        }

        return sql;
    }

    /**
     * 格式化参数（字符串加引号，NULL 值处理）
     */
    private String formatParameter(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof String || value instanceof Character) {
            return "'" + value + "'";
        }
        return value.toString();
    }

    /**
     * 记录 SQL（可按需写入日志/数据库）
     */
    private void logSQL(String sql) {
        System.out.println("[SQL日志] " + sql);
    }
}
