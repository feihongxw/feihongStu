package com.rj.stu.stuManagement.mapper;

import com.rj.stu.stuManagement.entity.Student;
import org.apache.ibatis.annotations.*;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Mapper
public interface StudentMapper {
//   删除
    int deleteByPrimaryKey(@Param("sno")Integer sno);

//  新增
    int insert(Student record);
//
    int insertSelective(Student record);
//按照学号查询
    Student selectByPrimaryKey(@Param("sno")Integer sno);
    Student selectBySname(@Param("sname")String sname);
//更新
    int updateByPrimaryKeySelective(Student record);

    int UpdatePwd(  Student student);
//
    int updateByPrimaryKey(Student record);

//    查询
    List<Student> QueryAll();

    int BatchUpdateSpwd(List<Map<String,String>> mapList);

    /**
     * delimiter $$
     * create procedure selectStuBySname(in name varchar(255))
     * begin
     *    select * from stu where sname=name;
     * end $$
     * delimiter ;
     * @param name
     * @return
     */
    @Select("call selectStuBySname(#{name})")
    Student queryByProcrdureBySname(@Param("sname")String name);
    @Select("<script>" +
            "SELECT * FROM stu WHERE 1=1 " +
            "<if test='sname != null and sname != \"\"'> AND sname LIKE CONCAT('%', #{sname}, '%') </if>" +
            "<if test='sage != 0'> AND sage = #{sage} </if>" +  // 假设0表示不按年龄查询
            "<if test='saddress != null and saddress != \"\"'> AND saddress LIKE CONCAT('%', #{saddress}, '%') </if>" +
            "</script>")
    List<Student> QuertByContion(@Param("sname")String sname, @Param("sage")int sage, @Param("saddress")String saddress);

    @SelectProvider(type = StudentSqlProvider.class, method = "queryByCondition")
    List<Student> QueryByCondition(@Param("sname") String sname,
                                   @Param("sage") int sage,
                                   @Param("saddress") String address);

}