package com.rj.stu.stuManagement.easyExcel;

import com.rj.stu.stuManagement.excelinout.ExcelData;
import com.rj.stu.stuManagement.interceptor.SqlLoggingListener;
import com.rj.stu.stuManagement.utils.DataSource4Use;
import com.rj.stu.stuManagement.utils.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
//@Scope(proxyMode = ScopedProxyMode.NO) // 禁用代理
@Slf4j
public class ExcelImportServiceImpl implements ExcelImportService {
    @Autowired
    private final JdbcTemplate jdbcTemplate;

    @Async("excelImportThreadPool")
    public CompletableFuture<Integer> processBatchAsync(List<ExcelData> batch,String pc) {
        try {
            int count = batchInsert(batch,pc);
            return CompletableFuture.completedFuture(count);
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }
    public int batchInsert(List<ExcelData> batch,String pc) {
        String sql = "INSERT INTO excel_data(name, data_id, address ,insetFlag) VALUES (?, ?, ?,?)";
        int batchSize = batch.size(); // 优化批处理大小  batch.size()
        jdbcTemplate.batchUpdate(sql, batch, batchSize, (ps, data) -> {
            ps.setString(1, data.getName());
            ps.setString(2, data.getDataId());
            ps.setString(3, data.getAddress());
            ps.setString(4, pc);
        });
        log.info("已插入{}条数据", batchSize);
        return batch.size();
    }


    @Override
    public int getActualCount(String pc) {
//        return jdbcTemplate.queryForObject(
//                "SELECT COUNT(*) FROM excel_data where insetFlag="+pc, Integer.class);
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM excel_data WHERE insetFlag = ?",
                Integer.class,
                pc  // 自动转义 + 加引号
        );
    }

    @Override
    public void repairMissingRecords() {
        // 实现您的数据修复逻辑
    }
}