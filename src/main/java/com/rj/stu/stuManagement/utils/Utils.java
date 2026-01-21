package com.rj.stu.stuManagement.utils;

import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.excelinout.ExcelData;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.sql.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class Utils {

    public static final String TABLENAME_STU="stu";
    public static final String TABLENAME_STU_KEY="sno";
    public static final String TABLENAME_FILES="files";
    public static final String TABLENAME_FILES_KEY="id";
    public static final String TABLENAME_EXCEL_DATA="excel_data";
    public static final String TABLENAME_EXCEL_DATA_KEY="id";
    public static final String TYPEDEL="delete";
    public static final String TYPEUPDATE="update";
    public static final String TYPEINSERT="insert";
    public static final String TYPEBATCHINSERT="batchinsert";
    public static final String TYPESELECT="select";



    public static byte[] readStream(InputStream inStream) throws Exception{
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int len = -1;
        while((len = inStream.read(buffer)) != -1){
            outStream.write(buffer, 0, len);
        }
        outStream.close();
        inStream.close();
        return outStream.toByteArray();
    }
    public static String getSql(String sql){
        String id =sql.substring(0,sql.indexOf(":"));
        sql=sql.substring(id.length()+1,sql.length());
        sql= StringUtils.trimWhitespace(sql);
        return sql;
    }
    public static String getType(String sql){
        String type="";
        if(sql.contains(TYPEDEL)){
            type=TYPEDEL;
        } else if (sql.contains(TYPEUPDATE)) {
            type=TYPEUPDATE;
        }else if (sql.contains(TYPESELECT)) {
            type=TYPESELECT;
        }else if (sql.contains(TYPEINSERT)) {
            type=TYPEINSERT;
        }

        if (sql.contains(TYPEINSERT)&&sql.contains(TYPESELECT)) {//insert int xxx select * from sss;
            type=TYPEINSERT;
        }
        return type;
    }
    public static void createCsvFile(String path,String tname,String content) throws IOException {
        File file=new File(path);
        FileOutputStream fileOutputStream=null;
        if(!file.exists()){
            file.createNewFile();
            fileOutputStream=new FileOutputStream(file);
            fileOutputStream.write(tname.getBytes("gbk"));
            fileOutputStream.flush();
            fileOutputStream.close();
        }
        OutputStreamWriter outputStreamWriter=new OutputStreamWriter(new FileOutputStream(path,true),"gbk");
        outputStreamWriter.write(content);
        outputStreamWriter.close();
    }
    public static String getContent(List<Student> list){
        String str="\r\n";
        Iterator iterator=list.iterator();
        while (iterator.hasNext()){
            Student student= (Student) iterator.next();
            str+=student.getSno()+","+student.getSname()+","+student.getSage()+","+student.getSaddress()+","+student.getSpwd()+","+student.getQx()+"\r\n";
        }
        return str;
    }
 public static final String STUCOL="sno,sname,sage,saddress,spwd,sqx";


    public static void InsertUpdateDelete(String sql, ConcurrentHashMap<Integer,Object> map)  {
        String url = "jdbc:mysql://localhost:3306/stumanagement";
        String username = "root";
        String password = "feihongxw";

        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (Map.Entry<Integer, Object> entry : map.entrySet()) {
                    Object value = entry.getValue();
                    if (value instanceof Number) {//long int 下面类型转换
                        pstmt.setObject(entry.getKey(), value);
                    } else if (value instanceof String) {
                        String strValue = (String) value;
                        pstmt.setBytes(entry.getKey(), strValue.getBytes(StandardCharsets.UTF_8));
                    }else if (value instanceof java.sql.Timestamp){
                        pstmt.setTimestamp(entry.getKey(), (java.sql.Timestamp)value);
                    }else{
                        //TODO
                    }
                }
                int affectedRows = pstmt.executeUpdate();

                if (sql.toLowerCase().contains("insert")&&affectedRows > 0) {
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            long id = rs.getLong(1);
                            System.out.println("插入ustiem表成功，生成ID: " + id);
                        }
                    }
                }else if(sql.toLowerCase().contains("update")&&affectedRows > 0){
                    System.out.println("更新成功");
                }else {
                    System.out.println("删除成功");
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
    }
    private static final SecureRandom secureRandom = new SecureRandom();

    public static int secureRandomInt(int bound) {
        return secureRandom.nextInt(bound);
    }

    public static String secureRandomString(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(secureRandom.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public static String[] getColumn(String table) {

        String url = "jdbc:mysql://localhost:3306/stumanagement";
        String username = "root";
        String password = "feihongxw";
        String[] fields = new String[0];
        List<String> fieldList = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(url, username, password);
             Statement stmt = connection.createStatement()) {

            // 查询表结构
            String sql = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS " +
                    "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = '" + table + "'";
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                fieldList.add(rs.getString("COLUMN_NAME"));
            }

            fields = fieldList.toArray(new String[0]);
            System.out.println("表字段数组：" + java.util.Arrays.toString(fields));
            

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fields;
    }

}
