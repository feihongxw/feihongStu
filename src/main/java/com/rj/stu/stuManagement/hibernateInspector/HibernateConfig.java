package com.rj.stu.stuManagement.hibernateInspector;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HibernateConfig {

    @Bean
    public SqlStatementInspector sqlStatementInspector() {
        return new SqlStatementInspector();
    }

    @Bean
    public ParameterBinderInterceptor parameterBinderInterceptor() {
        return new ParameterBinderInterceptor();
    }
}
