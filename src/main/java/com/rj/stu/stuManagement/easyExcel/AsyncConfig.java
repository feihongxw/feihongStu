package com.rj.stu.stuManagement.easyExcel;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "excelImportThreadPool")
    public Executor excelImportExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 4核CPU的最佳实践配置
        executor.setCorePoolSize(4);       // === CPU核心数
        executor.setMaxPoolSize(8);        // <= CPU核心数*2
        executor.setQueueCapacity(200);    // 重要！大幅减少队列长度（原100万是严重错误）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy()); // 改用Abort快速失败
        executor.setThreadNamePrefix("ExcelImport-");
        executor.setAllowCoreThreadTimeOut(true);  // 允许核心线程回收
        executor.setKeepAliveSeconds(30);  // 空闲线程存活时间
        executor.initialize();
        return executor;
    }

    @Bean(name = "excelExportThreadPool")
    public Executor excelExportExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 4核CPU的最佳实践配置
        executor.setCorePoolSize(4);       // === CPU核心数
        executor.setMaxPoolSize(8);        // <= CPU核心数*2
        executor.setQueueCapacity(200);    // 重要！大幅减少队列长度（原100万是严重错误）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy()); // 改用Abort快速失败
        executor.setThreadNamePrefix("ExcelExport-");
        executor.setAllowCoreThreadTimeOut(true);  // 允许核心线程回收
        executor.setKeepAliveSeconds(30);  // 空闲线程存活时间
        executor.initialize();
        return executor;
    }
}
