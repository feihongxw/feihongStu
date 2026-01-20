package com.rj.stu.stuManagement.easyExcel;


import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.rj.stu.stuManagement.excelinout.ExcelData;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

@Slf4j
public class ExcelDataListener extends AnalysisEventListener<ExcelData> {
    private final ExcelImportService service;
    private final int batchSize;
    private final String pc;
    private final BlockingQueue<ExcelData> buffer;
    private final List<Future<Integer>> futures = Collections.synchronizedList(new ArrayList<>());

    public ExcelDataListener(ExcelImportService service, int batchSize,String pc) {
        this.service = service;
        this.pc = pc;
        this.batchSize = batchSize;
        this.buffer = new ArrayBlockingQueue<>(batchSize * 2);
    }

    @Override
    public void invoke(ExcelData data, AnalysisContext context) {
        try {
            buffer.put(data); // 阻塞式写入确保不丢失
           // if (buffer.size() >= batchSize) submitBatch();
            if (buffer.size() >= 1000) submitBatch();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void submitBatch() throws InterruptedException {
        List<ExcelData> batch = new ArrayList<>(batchSize);
        buffer.drainTo(batch, batchSize);
        if (!batch.isEmpty()) {
            futures.add(service.processBatchAsync(batch,pc));
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        try {
            submitBatch(); // 处理最后一批
            for (Future<Integer> future : futures) {
                future.get(1, TimeUnit.MINUTES); // 等待完成
            }
        } catch (Exception e) {
            log.error("导入失败", e);
        }
    }
}
