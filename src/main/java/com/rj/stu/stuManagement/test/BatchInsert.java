package com.rj.stu.stuManagement.test;

import org.junit.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class BatchInsert {
    @Test
    public  void getStr(){
        String sql="HikariProxyPreparedStatement@893390400 wrapping com.mysql.cj.jdbc.ClientPreparedStatement: select * from stu";
        System.out.println(sql.substring(0,sql.indexOf(":")));
        String id =sql.substring(0,sql.indexOf(":"));
        sql=sql.substring(id.length()+1,sql.length());
        System.out.println(sql);
    }

    @Test
    public void insert(){
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            long start = System.currentTimeMillis();//计算花费时间
            conn = JDBCUtils.getConnection();
            conn.setAutoCommit(false);//不允许自动提交数据
            String sql = "insert into stu (sno, sname, sage, \n" +
                    "      saddress, spwd,qx)\n" +
                    "    values (?,?,?,?,?,?)";
            ps = conn.prepareStatement(sql);
            for(int i = 1;i<=30001;i++){
                ps.setInt(1,i);
                ps.setString(2,"zi"+i);
                ps.setInt(3,22);
                ps.setString(4,"中山北路");
                ps.setString(5,"EFG@AB");
                ps.setString(6,"test");

                //1、“攒”sql
                ps.addBatch();
                if(i%1000 == 0){
                    //2、执行batch
                    ps.executeBatch();
                    //3、清空batch
                    ps.clearBatch();
                }
            }
            //提交数据
            conn.commit();
            long end = System.currentTimeMillis();
            System.out.println(end-start+"ms");
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            JDBCUtils.closeResource(conn,ps);
        }
    }
}
