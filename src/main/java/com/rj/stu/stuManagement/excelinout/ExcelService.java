package com.rj.stu.stuManagement.excelinout;

import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import javax.persistence.EntityManager;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

@Service
public class ExcelService {

    private static final int BATCH_SIZE = 1000;

    @Autowired
    private ExcelDataRepository excelDataRepository;

    @Autowired
    private ExcelDataMapper excelDataMapper;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    @Qualifier("taskExecutor") // 指定 Bean 名称
    private ThreadPoolTaskExecutor executor; // 注入成功！

    // 单条插入或更新
    public void upsert(ExcelData excelData) {
        excelDataMapper.upsert(excelData);
    }

    // 批量插入或更新
    public void batchUpsert(List<ExcelData> excelData) {
        excelDataMapper.batchUpsert(excelData);
    }

    // 查询所有（测试用）
    public List<ExcelData> findAll() {
        return excelDataMapper.findAll();
    }

    // 导出Excel


    // 导入Excel
    @UtimeAnnotation(add = true, tname = "importExcelJb", type = "importExcelJb", describe = "importExcelJb")
    public void importExcelJb(MultipartFile file) throws IOException {
        // 使用局部批处理列表（非线程安全，但单线程操作更快）
        List<ExcelData> batchList = new ArrayList<>(BATCH_SIZE);

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            int physicalNumberOfRows = sheet.getPhysicalNumberOfRows();

            // 预分配批处理次数（可选优化）
            int expectedBatches = (int) Math.ceil((physicalNumberOfRows - 1.0) / BATCH_SIZE);
            List<Future<?>> futures = new ArrayList<>(expectedBatches);

            // 跳过标题行（rowNum=0）
            for (int rowNum = 1; rowNum < physicalNumberOfRows; rowNum++) {
                Row currentRow = sheet.getRow(rowNum);
                if (currentRow == null) continue;

                ExcelData data = new ExcelData();
                data.setName(getCellValue(currentRow.getCell(0)));
                data.setDataId(getCellValue(currentRow.getCell(1)));
                data.setAddress(getCellValue(currentRow.getCell(2)));
                batchList.add(data);

                // 达到批次大小时提交异步保存任务
                if (batchList.size() == BATCH_SIZE) {
                    //直接插入
                    //futures.add(submitBatch(new ArrayList<>(batchList)));
                    //去重：根据data_id,不同插入，一致更新非主键和data_id
                    futures.add( submitBatch4ExcelData(new ArrayList<>(batchList)));
                    batchList.clear();
                }
            }

            // 处理最后一批
            if (!batchList.isEmpty()) {
                //直接插入
                //futures.add(submitBatch(new ArrayList<>(batchList)));
                //去重：根据data_id,不同插入，一致更新非主键和data_id
                futures.add( submitBatch4ExcelData(new ArrayList<>(batchList)));
            }

            // 等待所有批处理任务完成
            waitAllFutures(futures);
        }
    }

    // 异步提交批处理任务（无队列竞争）
    private Future<?> submitBatch(List<ExcelData> batch) {
        return executor.submit(() -> {
            excelDataRepository.saveAll(batch);
        });
    }

    private Future<?> submitBatch4ExcelData(List<ExcelData> batch) {
        return executor.submit(() -> {
            batchUpsert(batch);
        });
    }

    // 安全等待所有Future完成
    private void waitAllFutures(List<Future<?>> futures) throws IOException {
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("导入被中断", e);
            } catch (ExecutionException e) {
                throw new IOException("批处理执行失败", e.getCause());
            }
        }
    }


    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    @UtimeAnnotation(add = true, tname = "generateTestDataPl", type = "generateTestDataPl", describe = "generateTestDataPl")
    public void generateTestDataPl(int totalCount) throws InterruptedException {
        final int batchSize = 5000;
        int threadCount = executor.getMaxPoolSize();
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int startIdx = i * (totalCount / threadCount);
            final int endIdx = (i == threadCount - 1) ? totalCount : startIdx + (totalCount / threadCount);

            executor.execute(() -> {
                // 每个线程单独开启事务
                TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
                transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
                com.github.javafaker.Faker faker = new com.github.javafaker.Faker();
                transactionTemplate.execute(status -> {
                    try {
                        List<ExcelData> batch = new ArrayList<>(batchSize);
                        for (int j = startIdx; j < endIdx; j++) {
                            ExcelData entity = new ExcelData();
                            entity.setName(faker.name().fullName());
                            entity.setDataId(faker.idNumber().valid());
                            entity.setAddress(faker.address().fullAddress());
                            batch.add(entity);

                            // 每批次提交一次
                            if (batch.size() % batchSize == 0) {
                                batch.forEach(entityManager::persist); // 保存到 JPA
                                entityManager.flush();     // 强制写入数据库
                                entityManager.clear();    // 清理一级缓存
                                batch.clear();
                            }
                        }
                        // 提交剩余数据
                        if (!batch.isEmpty()) {
                            batch.forEach(entityManager::persist);
                            entityManager.flush();
                            entityManager.clear();
                        }
                        return null;
                    } catch (Exception e) {
                        status.setRollbackOnly(); // 失败回滚
                        throw new RuntimeException("插入失败", e);
                    }
                });
                latch.countDown();
            });
        }
        latch.await(); // 等待所有线程完成
    }


    private void fillDataRow(Row row, ExcelData data) {
        row.createCell(0).setCellValue(data.getId());
        row.createCell(1).setCellValue(data.getName());
        row.createCell(2).setCellValue(data.getDataId());
        row.createCell(3).setCellValue(data.getAddress());

    }

}