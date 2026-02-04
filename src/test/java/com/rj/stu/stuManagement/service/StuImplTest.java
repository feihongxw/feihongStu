package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.mapper.StudentMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.List;

@SpringBootTest
public class StuImplTest {
    @Autowired
    private StuInterface stuInterface;
    @Resource(name="studentMapper")
    private StudentMapper studentMapper;

    @Test
    public void test1(){
        Student student=stuInterface.selectBySname("admin");
        System.out.println(student);
    }
    @Test
    public void test2(){
        List<Student> list=studentMapper.QueryAll();
        System.out.println("20260204:"+list.size());
    }

}
