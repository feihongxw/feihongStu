package com.rj.stu.stuManagement.easyExcel;

import com.rj.stu.stuManagement.excelinout.ExcelData;
import com.rj.stu.stuManagement.excelinout.ExcelDataMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public interface ExcelImportService {
    Future<Integer> processBatchAsync(List<ExcelData> batch,String pc);
    int getActualCount(String pc);
    void repairMissingRecords();
}

