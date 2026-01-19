package com.rj.stu.stuManagement.interceptor;


import net.ttddyy.dsproxy.listener.QueryExecutionListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 注册 datasource-proxy 的 SQL 拦截监听器。
 *
 * datasource-proxy-spring-boot-starter 会自动把监听器挂到所有 DataSource 上，
 * 因此 MyBatis + Hibernate 只要共用同一个 DataSource，SQL 都会被拦截到。
 */
@Configuration
public class DataSourceProxyConfig {

    @Bean
    public QueryExecutionListener sqlLoggingListener() {
        return new SqlLoggingListener();
    }
}