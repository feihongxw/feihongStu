package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.mapper.StudentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * stu实现类，使用@Resource 属性注入  @Resource(name="studentMapper")
 */
@Service
public class StuImpl implements StuInterface{
    @Resource(name="studentMapper")
    private StudentMapper studentMapper;
//    查询
    public List<Student> QuertAll() {
        List<Student> students = studentMapper.QueryAll();
        return students;
    }

    //    按照学号来查询学生信息
    public Student selectByPrimaryKey(Integer sno) {
        Student student = studentMapper.selectByPrimaryKey(sno);
        return student;
    }
//   按照姓名来查询学生信息
    @Override
    public Student selectBySname(String sname) {
        Student student = studentMapper.selectBySname(sname);
        return student;
    }

    //新增
    public boolean Add(Student student) {
        int i = studentMapper.insert(student);
        if(i>0)
            return true;
        else
          return false;
    }
//删除
    public boolean Del(int sno) {
        int i = studentMapper.deleteByPrimaryKey(sno);
        if(i>0)
            return true;
        else
            return false;
    }
// 更新
    public boolean Update(Student student) {
        int i = studentMapper.updateByPrimaryKey(student);
        if(i>0)
            return true;
        else
            return false;
    }

    public boolean UpdatePwd(Student student) {
        int i = studentMapper.UpdatePwd(student);
        if(i>0)
            return true;
        else
            return false;
    }

    @Override
    public boolean BatchUpdateSpwd(List<Map<String, String>> mapList) {
        int i = studentMapper.BatchUpdateSpwd(mapList);
        if(i>0)
            return true;
        else
            return false;
    }

    @Override
    public Student queryProcedureBySname(String sname) {
        return studentMapper.queryByProcrdureBySname(sname);
    }

    @Override
    public List<Student> QuertByContion(String sname, int sage, String address) {
        List<Student> students = studentMapper.QuertByContion(sname,sage,address);
        return students;
    }


}
