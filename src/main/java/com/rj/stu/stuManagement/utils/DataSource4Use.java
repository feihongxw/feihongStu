package com.rj.stu.stuManagement.utils;

import com.rj.stu.stuManagement.interceptor.SqlLoggingListener;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;
import org.springframework.boot.jdbc.DataSourceBuilder;

import javax.sql.DataSource;

public class DataSource4Use {
    // JDBC 连接信息（可优化为从配置文件读取）
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/stumanagement?rewriteBatchedStatements=true";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "feihongxw";
    public static final DataSource getDDataSourceWithSqlLoggingListener(){
        DataSource dataSource = ProxyDataSourceBuilder.create(
                DataSourceBuilder.create()
                        .url(JDBC_URL)
                        .username(JDBC_USER)
                        .password(JDBC_PASSWORD)
                        .build()
        ).listener(new SqlLoggingListener()).build();
        return dataSource;
    }

}
