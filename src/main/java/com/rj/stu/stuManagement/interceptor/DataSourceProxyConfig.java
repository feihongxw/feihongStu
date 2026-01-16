//package com.rj.stu.stuManagement.interceptor;
//TODO
//import net.ttddyy.dsproxy.listener.logging.SLF4JQueryLoggingListener;
//import net.ttddyy.dsproxy.support.ProxyDataSource;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.jdbc.DataSourceBuilder;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;
//
//import javax.sql.DataSource;
//
//@Configuration
//public class DataSourceProxyConfig {
//
//    @Autowired
//    private DataSourceProperties dataSourceProperties;  // 你的数据源配置
//
//    @Bean
//    @Primary  // 确保优先使用代理数据源
//    public DataSource proxiedDataSource() {
//        // 1. 创建原始数据源（根据你的环境调整）
//        DataSource realDataSource = DataSourceBuilder.create()
//                .url(dataSourceProperties.getUrl())
//                .username(dataSourceProperties.getUsername())
//                .password(dataSourceProperties.getPassword())
//                .driverClassName(dataSourceProperties.getDriverClassName())
//                .build();
//
//        // 2. 创建代理数据源
//        ProxyDataSource proxyDataSource = new ProxyDataSource();
//        proxyDataSource.setDataSource(realDataSource);  // 包装原始数据源
//
//        // 3. 配置拦截器（按需选择）
//        proxyDataSource.setListener(new SLF4JQueryLoggingListener() {{
//            // 打印完整SQL（包含参数和执行时间）
//            setLogLevel(SLF4JQueryLoggingListener.LogLevel.INFO);
//            setQueryLogEntryCreator(new DefaultQueryLogEntryCreator() {{
//                // 显示参数值（默认是 ? 占位符）
//                setMultiline(true);
//            }});
//        }});
//
//        // 4. 可选：添加性能统计监听器
//        proxyDataSource.addListener(new MyPerformanceListener());
//
//        return proxyDataSource;
//    }
//}
