package com.rj.stu.stuManagement.excelinout;

import com.monitorjbl.xlsx.StreamingReader;
import com.sun.xml.bind.v2.TODO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
@Component
@Transactional
@Slf4j
public class ExcelImporter {
    private static final int BATCH_SIZE = 1000; // 批处理大小调整
    private static final int MAX_THREADS = Runtime.getRuntime().availableProcessors() * 2; // 线程池大小
    private static final int MEMORY_LIMIT_MB = 256; // 单批次内存限制(MB)

    // 使用有界队列线程池
    private final ExecutorService executorService = new ThreadPoolExecutor(
            MAX_THREADS / 2,
            MAX_THREADS,
            60L, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(100),
            new ThreadPoolExecutor.CallerRunsPolicy());
    @Autowired
    private ExcelDataMapper excelDataMapper;

    /**
     * 导入Excel数据 (优化版)
     */
    @Transactional(rollbackFor = Exception.class, timeout = 1800)
    public void importExcelJb(MultipartFile file) throws IOException {
        // 内存监控器
        MemoryMonitor memoryMonitor = new MemoryMonitor(MEMORY_LIMIT_MB);

        // 使用Sax方式流式读取Excel大文件
        try (InputStream inputStream = file.getInputStream()) {
            Workbook workbook = StreamingReader.builder()
                    .rowCacheSize(100)    // 缓存行数
                    .bufferSize(4096)     // 缓冲区大小
                    .open(inputStream);   // 打开输入流

            Sheet sheet = workbook.getSheetAt(0);
            AtomicInteger rowCounter = new AtomicInteger(0);
            List<ExcelData> batchList = new ArrayList<>(BATCH_SIZE);
            List<Future<Integer>> futures = new ArrayList<>();

            // 迭代器方式读取行
            for (Row currentRow : sheet) {
                if (rowCounter.getAndIncrement() == 0) {
                    continue; // 跳过标题行
                }

                if (currentRow == null) {
                    continue;
                }

                // 流式处理单元格
                ExcelData data = new ExcelData();
                data.setName(getCellValueSafely(currentRow, 0));
                data.setDataId(getCellValueSafely(currentRow, 1));
                data.setAddress(getCellValueSafely(currentRow, 2));

                batchList.add(data);

                // 内存检查
                if (memoryMonitor.isMemoryLow() || batchList.size() >= BATCH_SIZE) {
                    futures.add(processBatch(batchList));
                    batchList = new ArrayList<>(BATCH_SIZE);

                    // 等待内存释放
                    if (memoryMonitor.isMemoryCritical()) {
                        waitForMemoryRelease(futures, memoryMonitor);
                    }
                }
            }

            // 处理最后一批数据
            if (!batchList.isEmpty()) {
                futures.add(processBatch(batchList));
            }

            // 等待所有任务完成
            waitAllFutures(futures);

            // 记录统计信息
            logStats(rowCounter.get() - 1, futures);
        } finally {
            // 清理资源
           // executorService.shutdown();
        }
    }

    private Future<Integer> processBatch(List<ExcelData> batch) {
        List<ExcelData> batchCopy = new ArrayList<>(batch);
        return executorService.submit(() -> {
            try {
                // 去重并批量处理
                return handleBatchWithRetry(batchCopy);
            } finally {
                batchCopy.clear(); // 帮助GC
            }
        });
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int handleBatchWithRetry(List<ExcelData> batch) {
        // 实现您的批处理操作逻辑（根据data_id去重）
        return excelDataMapper.batchUpsertRetureCount(batch);

    }

    private String getCellValueSafely(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) {
            return null;
        }
        return cell.toString();
    }

    private void waitAllFutures(List<Future<Integer>> futures) {
        AtomicInteger errorCount = new AtomicInteger();

        futures.forEach(future -> {
            try {
                future.get(5, TimeUnit.MINUTES);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                errorCount.incrementAndGet();
            } catch (Exception e) {
                errorCount.incrementAndGet();
                log.error("批处理失败: {}", e.getMessage());
                // 部分失败继续执行
            }
        });

        if (errorCount.get() > 0) {
            log.error(errorCount.get() + "个批次处理失败");
        }
    }

    private void waitForMemoryRelease(List<Future<Integer>> futures, MemoryMonitor monitor) {
        while (monitor.isMemoryCritical() && !futures.isEmpty()) {
            try {
                Future<Integer> future = futures.remove(0);
                future.get(1, TimeUnit.SECONDS);
                Thread.sleep(100); // 短暂暂停
            } catch (Exception e) {
                // 处理异常
            }
        }
    }

    private void logStats(int totalRows, List<Future<Integer>> futures) {
        int successCount = futures.stream().mapToInt(f -> {
            try {
                return f.get();
            } catch (Exception e) {
                return 0;
            }
        }).sum();

        System.out.printf("导入完成: 总数=%d, 成功=%d, 失败=%d%n",
                totalRows, successCount, totalRows - successCount);
    }

    /**
     * 内存监控工具类
     */
    private static class MemoryMonitor {
        private final long warningThreshold;
        private final long criticalThreshold;

        public MemoryMonitor(int limitMB) {
            this.warningThreshold = limitMB * 1024L * 1024 * 70 / 100; // 70%时警告
            this.criticalThreshold = limitMB * 1024L * 1024 * 90 / 100; // 90%时严重
        }

        public boolean isMemoryLow() {
            Runtime runtime = Runtime.getRuntime();
            long usedMemory = runtime.totalMemory() - runtime.freeMemory();
            return usedMemory > warningThreshold;
        }

        public boolean isMemoryCritical() {
            Runtime runtime = Runtime.getRuntime();
            long usedMemory = runtime.totalMemory() - runtime.freeMemory();
            return usedMemory > criticalThreshold;
        }
    }
}

