package com.rj.stu.stuManagement.excelinout;

import org.apache.ibatis.annotations.*;
import org.apache.ibatis.mapping.StatementType;

import java.util.List;
import java.util.Map;

//@Mapper
public interface ExcelDataMapper {
    // 单条插入或更新
    @Insert("INSERT INTO excel_data ( name, data_id, address, insetFlag) VALUES ( #{name}, #{dataId}, #{address}, #{insetFlag}) " +
            "ON DUPLICATE KEY UPDATE name = #{name}, address = #{address}, insetFlag=#{insetFlag}")
    void upsert(ExcelData excelData);

    // 批量插入或更新（使用 <script> 动态 SQL）
    // ON DUPLICATE KEY UPDATE MySQL 的 ON DUPLICATE KEY UPDATE 必须依赖主键（PRIMARY KEY）或唯一索引（UNIQUE KEY）
    // 来判断重复。如果你的表没有为 data_id 设置唯一约束，MySQL 会认为每次插入都是新数据，导致重复插入而非更新。
    @Insert({
            "<script>",
            "INSERT INTO excel_data (name, data_id, address,insetFlag) VALUES ",
            "<foreach collection='list' item='user' separator=','>",
            "( #{user.name}, #{user.dataId}, #{user.address},#{user.insetFlag})",
            "</foreach>",
            "ON DUPLICATE KEY UPDATE name = VALUES(name),  address = VALUES(address),  insetFlag = VALUES(insetFlag",
            "</script>"
    })
    void batchUpsert(List<ExcelData> list);

//    @Insert({
//            "<script>",
//            "INSERT INTO excel_data (name, data_id, address) VALUES ",
//            "<foreach collection='list' item='user' separator=','>",
//            "  (#{user.name}, #{user.dataId}, #{user.address})",
//            "</foreach>",
//            "ON DUPLICATE KEY UPDATE name = VALUES(name), address = VALUES(address)",
//            "</script>"
//    })
//    int batchUpsertRetureCount(@Param("list") List<ExcelData> list);  // 返回成功影响的记录数（插入+更新的总行数）

//    @Insert({
//            "<script>",
//            "INSERT INTO excel_data (name, data_id, address) VALUES ",
//            "<foreach collection='list' item='item' separator=','>",
//            "(#{item.name}, #{item.dataId}, #{item.address})",
//            "</foreach>",
//            "ON DUPLICATE KEY UPDATE",
//            "name = VALUES(name), address = VALUES(address)",
//            "</script>"
//    })
//    int batchUpsertRetureCount(@Param("list") List<ExcelData> list);// 返回成功影响的记录数（插入+更新的总行数）

    @Insert({
            "<script>",
            "INSERT INTO excel_data (name, data_id, address,insetFlag) VALUES ",
            "<foreach collection='list' item='item' separator=','>",
            "(#{item.name}, #{item.dataId}, #{item.address}, #{item.insetFlag})",
            "</foreach>",
            "ON DUPLICATE KEY UPDATE",
            "name = VALUES(name), address = VALUES(address)",
            "</script>"
    })
    @Options(
            flushCache = Options.FlushCachePolicy.TRUE,
            timeout = 600
    )
    int batchUpsertRetureCount(@Param("list") List<ExcelData> list);

    // 查询所有用户（测试用）
    @Select("SELECT * FROM excel_data")
    List<ExcelData> findAll();

    @Insert("<script>" +
            "INSERT INTO excel_data(name, data_id, address, insetFlag) VALUES " +
            "<foreach collection='list' item='item' separator=','>(#{item.name}, #{item.dataId}, #{item.address},#{item.insetFlag})</foreach>" +
            "</script>")
    @Options(useGeneratedKeys = false, fetchSize = 1000)
    void trueBatchInsert(List<ExcelData> list);
}
