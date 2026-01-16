package com.rj.stu.stuManagement.init;

import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.mapper.StudentMapper;
import com.rj.stu.stuManagement.service.StuInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

@Service
public class init4update {
    @Autowired
    private StuInterface stuInterface;

    /**
     * 更新admin的age+1
     */
    //@PostConstruct
    public void initupdate4stu(){
        Student stu=stuInterface.selectBySname("admin");
        stu.setSage(stu.getSage()+1);
        stuInterface.Update(stu);

    }




}
