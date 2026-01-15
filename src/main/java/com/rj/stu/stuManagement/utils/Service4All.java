package com.rj.stu.stuManagement.utils;

import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.sql.Connection;
import java.sql.DriverManager;

@Service
public class Service4All {
    @Autowired
    @Qualifier("taskExecutor") // 指定 Bean 名称
    private  ThreadPoolTaskExecutor executors; // 注入成功！
    //executor 上面是非static注入，下面是使用set注入
    private static ThreadPoolTaskExecutor executor;
    @Autowired  // 注入到非静态字段或方法
    private void setExecutor(ThreadPoolTaskExecutor executor) {
        Service4All.executor = executor;  // 手动赋值给静态成员
    }



    // JDBC 连接信息（可优化为从配置文件读取）
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/stumanagement";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "feihongxw";


    public static <T> T[] removeFirstElement(T[] array) {
        if (array == null || array.length == 0) {
            return array;
        }
        return Arrays.copyOfRange(array, 1, array.length);
    }
    @UtimeAnnotation(add = true, tname = "exportExcel4Thread", type = "exportExcel4Thread", describe = "exportExcel4Thread")
    public  void exportExcel4Thread(HttpServletResponse response,String tableName) throws Exception {
        // 使用SXSSFWorkbook来处理大数据量
        Workbook workbook = new SXSSFWorkbook(100);
        Sheet sheet = workbook.createSheet("Data");
        Connection connection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
        // 1. 获取表的字段名（列名）
        List<String> columnNames = getColumnNames(connection, tableName);
        columnNames.remove(0);//去掉主键，否则导入会失败
        String[] headers = columnNames.toArray(new String[0]);
        // 2. 查询所有数据
        String sql = "SELECT * FROM " + tableName;
        List<Object[]> dataList = queryData(connection, sql);

        // 创建标题行
        Row headerRow = sheet.createRow(0);
        //String[] headers = { "名称", "数据ID", "地址"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // 原子计数器用于行号（从1开始跳过标题行）
        AtomicInteger rowCounter = new AtomicInteger(1);

        // 使用CountDownLatch同步线程
        long totalCount =dataList.size();
        int totalPages = (int) Math.ceil((double) totalCount / 1000);
        CountDownLatch latch = new CountDownLatch(totalPages);

        // 分批查询数据
        for (int page = 0; page < totalPages; page++) {
            final int currentPage = page;
            executor.execute(() -> {
                try {
                    synchronized (sheet) {
                        for (int rowIdx = 0; rowIdx < dataList.size(); rowIdx++) {
                            Row row = sheet.createRow(rowIdx + 1);
                            Object[] rowData = dataList.get(rowIdx);
                            rowData = removeFirstElement(rowData);
                            for (int colIdx = 0; colIdx < rowData.length; colIdx++) {
                                Cell cell = row.createCell(colIdx);
                                Object value = rowData[colIdx];

                                if (value == null) {
                                    cell.setCellValue("");
                                } else if (value instanceof String) {
                                    cell.setCellValue((String) value);
                                } else if (value instanceof Number) {
                                    cell.setCellValue(((Number) value).doubleValue());
                                } else if (value instanceof Boolean) {
                                    cell.setCellValue((Boolean) value);
                                } else {
                                    cell.setCellValue(value.toString());
                                }
                            }
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        // 等待所有任务完成
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Export interrupted", e);
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=export_data.xlsx");

        // 写入响应流
        try (OutputStream outputStream = response.getOutputStream()) {
            workbook.write(outputStream);
        } finally {
            if (workbook instanceof SXSSFWorkbook) {
                ((SXSSFWorkbook) workbook).dispose();
            }
            workbook.close();
        }
    }

    /**
     * 获取表的字段名列表
     */
    private static List<String> getColumnNames(Connection connection, String tableName) throws SQLException {
        List<String> columns = new ArrayList<>();
        DatabaseMetaData metaData = connection.getMetaData();
        try (ResultSet rs = metaData.getColumns(null, null, tableName, null)) {
            while (rs.next()) {
                columns.add(rs.getString("COLUMN_NAME"));
            }
        }
        return columns;
    }

    /**
     * 查询数据并返回 List<Object[]>
     */
    private static List<Object[]> queryData(Connection connection, String sql) throws SQLException {
        List<Object[]> dataList = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                dataList.add(row);
            }
        }
        return dataList;
    }

    /**
     * 写入 Excel
     */
    private static void writeToExcel(HttpServletResponse response,List<String> headers, List<Object[]> data) throws Exception {
        // 使用 SXSSFWorkbook（适合大数据量）
//        try (Workbook workbook = new SXSSFWorkbook();
//             FileOutputStream fos = new FileOutputStream(filePath)) {
        try (Workbook workbook = new SXSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Sheet1");

            // 1. 写入表头
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
            }

            // 2. 写入数据
            for (int rowIdx = 0; rowIdx < data.size(); rowIdx++) {
                Row row = sheet.createRow(rowIdx + 1);
                Object[] rowData = data.get(rowIdx);

                for (int colIdx = 0; colIdx < rowData.length; colIdx++) {
                    Cell cell = row.createCell(colIdx);
                    Object value = rowData[colIdx];

                    if (value == null) {
                        cell.setCellValue("");
                    } else if (value instanceof String) {
                        cell.setCellValue((String) value);
                    } else if (value instanceof Number) {
                        cell.setCellValue(((Number) value).doubleValue());
                    } else if (value instanceof Boolean) {
                        cell.setCellValue((Boolean) value);
                    } else {
                        cell.setCellValue(value.toString());
                    }
                }
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=export_data.xlsx");

            // 写入响应流
            try (OutputStream outputStream = response.getOutputStream()) {
                workbook.write(outputStream);
            } finally {
                if (workbook instanceof SXSSFWorkbook) {
                    ((SXSSFWorkbook) workbook).dispose();
                }
                workbook.close();
            }
        }
    }

}
