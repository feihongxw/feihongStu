package com.rj.stu.stuManagement.utils;

import com.rj.stu.stuManagement.interceptor.SqlLoggingListener;
import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.concurrent.atomic.AtomicReference;

import static dk.brics.automaton.StringUnionOperations.build;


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

    @Autowired
    private  JdbcTemplate jdbcTemplate;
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
    public void exportExcel4ThreadAq(HttpServletResponse response, String tableName) throws Exception {
        // 1. 使用SXSSFWorkbook并明确指定SXSSFSheet类型
        SXSSFWorkbook workbook = new SXSSFWorkbook(1000); // 增大内存缓冲
        SXSSFSheet sheet = workbook.createSheet(tableName); // 关键修改：直接使用SXSSFSheet

        // 2. 异常收集器
        final AtomicReference<Exception> asyncException = new AtomicReference<>();

        try  {
            // 3. 单线程初始化标题
            List<String> columnNames = getColumnNames(jdbcTemplate, tableName);
            String keyId=columnNames.get(0);
            columnNames.remove(0); // 移除主键
            if(tableName.equals("excel_data")){
                columnNames.remove(columnNames.size()-1);
            }
            String dczd=String.join(", ", columnNames);


            synchronized (workbook) { // 使用workbook作为锁对象
                Row headerRow = sheet.createRow(0);
                for (int i = 0; i < columnNames.size(); i++) {
                    headerRow.createCell(i).setCellValue(columnNames.get(i));
                }
            }

            // 4. 分页配置
            final long totalCount = getTotalCount(jdbcTemplate, tableName);
            final int batchSize = 5000;
            final int totalBatches = (int) Math.ceil((double) totalCount / batchSize);

            // 5. 并发控制
            final AtomicInteger rowCounter = new AtomicInteger(1);
            final CountDownLatch latch = new CountDownLatch(totalBatches);
            final ExecutorService executor = Executors.newFixedThreadPool(
                    Math.min(8, Runtime.getRuntime().availableProcessors())
            );

            // 6. 批处理任务
            for (int batch = 0; batch < totalBatches; batch++) {
                final int currentBatch = batch;
                executor.execute(() -> {

                    try (Connection batchConn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD)) {
                        String sql = String.format(
                                "SELECT %s FROM %s ORDER BY %s LIMIT %d OFFSET %d",
                                dczd,tableName, keyId, batchSize, currentBatch * batchSize
                        );
                        List<Object[]> batchData = queryData(jdbcTemplate, sql);

                        // 7. 核心写入逻辑（使用SXSSFSheet特有方法）
                        synchronized (workbook) {
                            for (Object[] rowData : batchData) {
                                int currentRowNum = rowCounter.getAndIncrement();
                                Row row = sheet.createRow(currentRowNum);

                                for (int colIdx = 1; colIdx < rowData.length+1; colIdx++) {
                                    Cell cell = row.createCell(colIdx - 1);
                                    setCellValue(cell, rowData[colIdx-1]);
                                }

                                // 关键修改：正确调用flushRows（每100行刷新）
                                if (currentRowNum % 100 == 0) {
                                    sheet.flushRows(100); // 现在可以编译通过
                                }
                            }
                        }
                    } catch (Exception e) {
                        asyncException.compareAndSet(null, e);
                    } finally {
                        latch.countDown();
                    }
                });
            }

            // 8. 等待完成
            latch.await();
           // executor.shutdown();

            if (asyncException.get() != null) {
                throw asyncException.get();
            }

            // 9. 最终输出
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition",
                    "attachment; filename=" + URLEncoder.encode(tableName + "_export.xlsx", "UTF-8"));

            sheet.flushRows(Integer.MAX_VALUE); // 刷新剩余所有行
            workbook.write(response.getOutputStream());

        } finally {
            // 10. 确保清理临时文件
            if (workbook != null) {
                workbook.close();
                workbook.dispose();
            }
        }
    }

    // ------------ 关键工具方法 ------------
    private List<Object[]> queryDataWithRetry(Connection conn, String sql, int maxRetries) throws SQLException, InterruptedException {
        for (int i = 0; i < maxRetries; i++) {
            try (PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                List<Object[]> result = new ArrayList<>(rs.getFetchSize());
                ResultSetMetaData meta = rs.getMetaData();
                while (rs.next()) {
                    Object[] row = new Object[meta.getColumnCount()];
                    for (int j = 1; j <= meta.getColumnCount(); j++) {
                        row[j-1] = rs.getObject(j);
                    }
                    result.add(row);
                }
                return result;
            } catch (SQLException e) {
                if (i == maxRetries - 1) throw e;
                Thread.sleep(1000 * (i + 1)); // 指数退避
            }
        }
        return Collections.emptyList();
    }

    private void setCellValueWithFallback(Cell cell, Object value) {
        try {
            if (value == null) {
                cell.setBlank();
            } else if (value instanceof Number) {
                cell.setCellValue(((Number) value).doubleValue());
            } else if (value instanceof Boolean) {
                cell.setCellValue((Boolean) value);
            } else if (value instanceof Date) {
                cell.setCellValue((Date) value);
            } else {
                cell.setCellValue(value.toString());
            }
        } catch (Exception e) {
            cell.setCellValue("[ERROR] " + e.getMessage());
        }
    }

    private void quietlyDispose(SXSSFWorkbook workbook) {
        try {
            if (workbook != null) {
                workbook.close();
                workbook.dispose();
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * 通用的分批数据查询方法
     * @param conn 数据库连接
     * @param sql 查询语句（需包含LIMIT和OFFSET）
     * @return 数据列表（每行Object[]）
     */
    private List<Object[]> queryDataw(Connection conn, String sql) throws SQLException {
        List<Object[]> result = new ArrayList<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    // 根据列类型安全获取数据
                    row[i-1] = getResultSetValue(rs, metaData, i);
                }
                result.add(row);
            }
        }
        return result;
    }

    /**
     * 安全获取ResultSet中的值（处理NULL和特殊类型）
     */
    private Object getResultSetValue(ResultSet rs, ResultSetMetaData metaData, int index) throws SQLException {
        int type = metaData.getColumnType(index);

        switch (type) {
            case Types.VARCHAR:
            case Types.CHAR:
            case Types.LONGVARCHAR:
                return rs.getString(index);

            case Types.INTEGER:
            case Types.SMALLINT:
            case Types.TINYINT:
                return rs.getObject(index, Integer.class);

            case Types.BIGINT:
                return rs.getObject(index, Long.class);

            case Types.DECIMAL:
            case Types.NUMERIC:
                return rs.getBigDecimal(index);

            case Types.DOUBLE:
            case Types.FLOAT:
                return rs.getObject(index, Double.class);

            case Types.BOOLEAN:
            case Types.BIT:
                return rs.getBoolean(index);

            case Types.DATE:
                return rs.getDate(index);

            case Types.TIMESTAMP:
                return rs.getTimestamp(index);

            default:
                // 其他类型转为String
                Object obj = rs.getObject(index);
                return obj != null ? obj.toString() : null;
        }
    }
    public long getTotalCount(JdbcTemplate jdbcTemplate, String tableName) {
        // 校验表名是否合法（防止 SQL 注入）
        if (!tableName.matches("[a-zA-Z0-9_]+")) {
            throw new IllegalArgumentException("非法的表名: " + tableName);
        }

        String sql = "SELECT COUNT(*) FROM " + tableName;
        return jdbcTemplate.queryForObject(sql, Long.class);
    }
//    private long getTotalCount(Connection conn, String tableName) throws SQLException {
//        try (Statement stmt = conn.createStatement();
//             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
//            return rs.next() ? rs.getLong(1) : 0;
//        }
//    }

    private void setCellValue(Cell cell, Object value) {
        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else {
            cell.setCellValue(value.toString());
        }
    }
    public  void exportExcel4Thread(HttpServletResponse response,String tableName) throws Exception {
        // 使用SXSSFWorkbook来处理大数据量
        Workbook workbook = new SXSSFWorkbook(100);
        Sheet sheet = workbook.createSheet("Data");
        //Connection connection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
        // 1. 获取表的字段名（列名）
        List<String> columnNames = getColumnNames(jdbcTemplate, tableName);
        columnNames.remove(0);//去掉主键，否则导入会失败
        String[] headers = columnNames.toArray(new String[0]);
        // 2. 查询所有数据
        String sql = "SELECT * FROM " + tableName;
        List<Object[]> dataList = queryData(jdbcTemplate, sql);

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
    public List<String> getColumnNames(JdbcTemplate jdbcTemplate, String tableName) {
        return jdbcTemplate.execute((Connection connection) -> {
            List<String> columnNames = new ArrayList<>();

            try (ResultSet rs = connection.getMetaData().getColumns(
                    null,          // catalog（数据库名称，默认 null）
                    null,          // schema（模式名称，默认 null）
                    tableName,     // 表名
                    null           // 列名（null 表示所有列）
            )) {
                while (rs.next()) {
                    columnNames.add(rs.getString("COLUMN_NAME"));
                }
            }

            return columnNames;
        });
    }
//    private static List<String> getColumnNames(Connection connection, String tableName) throws SQLException {
//        List<String> columns = new ArrayList<>();
//        DatabaseMetaData metaData = connection.getMetaData();
//        try (ResultSet rs = metaData.getColumns(connection.getCatalog(), connection.getSchema(), tableName, null)) {
//            while (rs.next()) {
//                columns.add(rs.getString("COLUMN_NAME"));
//            }
//        }
//        return columns;
//    }

    /**
     * 查询数据并返回 List<Object[]>
     */
    public List<Object[]> queryData(JdbcTemplate jdbcTemplate, String sql) {
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ResultSetMetaData metaData = rs.getMetaData();
            Object[] row = new Object[metaData.getColumnCount()];
            for (int i = 0; i < row.length; i++) {
                row[i] = rs.getObject(i + 1); // JDBC 列索引从 1 开始
            }
            return row;
        });
    }
//    private static List<Object[]> queryData(Connection connection, String sql) throws SQLException {
//        List<Object[]> dataList = new ArrayList<>();
//        try (Statement stmt = connection.createStatement();
//             ResultSet rs = stmt.executeQuery(sql)) {
//            ResultSetMetaData metaData = rs.getMetaData();
//            int columnCount = metaData.getColumnCount();
//
//            while (rs.next()) {
//                Object[] row = new Object[columnCount];
//                for (int i = 1; i <= columnCount; i++) {
//                    row[i - 1] = rs.getObject(i);
//                }
//                dataList.add(row);
//            }
//        }
//        return dataList;
//    }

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
