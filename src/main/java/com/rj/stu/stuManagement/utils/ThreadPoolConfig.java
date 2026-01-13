package com.rj.stu.stuManagement.utils;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class ThreadPoolConfig {
    /**
     * Spring 不推荐也不支持 @Autowired + static 字段注入。
     * 改为非静态变量后，Spring 会自动注入。
     * @Autowired
     * @Qualifier("taskExecutor")
     *
     */
    @Bean(name = "taskExecutor") // 可使用 @Qualifier("taskExecutor") 注入
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);      // 核心线程数
        executor.setMaxPoolSize(20);       // 最大线程数
        executor.setQueueCapacity(500);    // 任务队列大小
        executor.setThreadNamePrefix("ExcelAsync-"); // 线程名前缀
        executor.initialize();             // 初始化
        return executor;
    }
}