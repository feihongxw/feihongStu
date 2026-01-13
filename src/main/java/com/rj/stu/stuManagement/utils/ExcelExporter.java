package com.rj.stu.stuManagement.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.io.FileOutputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExcelExporter {

    // JDBC 连接信息（可优化为从配置文件读取）
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/stumanagement";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "feihongxw";

    /**
     * 导出表的所有数据到 Excel
     *
     * @param tableName 表名（如 "users"）
     * @param outputPath Excel 文件输出路径（如 "output.xlsx"）
     */
    public static void exportTableToExcel(String tableName, String outputPath) {
        try (Connection connection = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD)) {
            // 1. 获取表的字段名（列名）
            List<String> columnNames = getColumnNames(connection, tableName);

            // 2. 查询所有数据
            String sql = "SELECT * FROM " + tableName;
            List<Object[]> dataList = queryData(connection, sql);

            // 3. 写入 Excel
            writeToExcel(columnNames, dataList, outputPath);

            System.out.println("导出成功！文件路径：" + outputPath);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("导出失败：" + e.getMessage());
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
    private static void writeToExcel(List<String> headers, List<Object[]> data, String filePath) throws Exception {
        // 使用 SXSSFWorkbook（适合大数据量）
        try (Workbook workbook = new SXSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(filePath)) {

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

            workbook.write(fos);
        }
    }

    // 测试
    public static void main(String[] args) {
        String tableName = "ustiem";  // 替换为你的表名
        String outputPath = "D:/export_data.xlsx";  // 输出路径
        exportTableToExcel(tableName, outputPath);
    }
}

