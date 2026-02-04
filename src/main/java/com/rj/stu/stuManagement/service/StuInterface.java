package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Student;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface StuInterface {
    //    查询
    List<Student> QuertAll();

    //    按照学号来查询学生信息
    Student selectByPrimaryKey(Integer sno);

    //按照学生姓名查询
    Student selectBySname(String sname);

    //    新增
    boolean Add(Student student);

    //    删除
    boolean Del(int sno);

    //    修改
    boolean Update(Student student);

    boolean BatchUpdateSpwd(List<Map<String, String>> mapList);

    Student queryProcedureBySname(String sname);

    List<Student> QuertByContion(String sname, int sage, String address);

    boolean UpdatePwd(Student student);
}
