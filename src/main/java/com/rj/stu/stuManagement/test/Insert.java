package com.rj.stu.stuManagement.test;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;

public class Insert {


    @Test
    public void insert(){
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            long start = System.currentTimeMillis();//计算花费时间
            conn = JDBCUtils.getConnection();
            FileInputStream fi=new FileInputStream("D:\\work\\test\\stu.tt");
            //将文件转换成byte[]
            ByteArrayOutputStream byteArrayOutputStream=new ByteArrayOutputStream();
            byte[] bytes=new byte[1024];
            int len;
            while ((len=fi.read(bytes))!=-1){
                byteArrayOutputStream.write(bytes,0,len);
            }
            byte[] data=byteArrayOutputStream.toByteArray();
            System.out.println(data);
            String sql = "insert into img (ifile)   values (?)";
            ps = conn.prepareStatement(sql);
                ps.setBytes(1,data);
                ps.execute();


            long end = System.currentTimeMillis();
            System.out.println(end-start+"ms");
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            JDBCUtils.closeResource(conn,ps);
        }
    }
}
