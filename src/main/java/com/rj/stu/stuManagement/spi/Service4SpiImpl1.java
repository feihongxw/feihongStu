package com.rj.stu.stuManagement.spi;

import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.mapper.StudentMapper;
import com.rj.stu.stuManagement.service.StuInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class Service4SpiImpl1 implements Service4Spi{

    @Override
        public void execute( StuInterface stuInterface){
            Student stu=stuInterface.selectBySname("zi9");
            stu.setSage(stu.getSage()+1);
        stuInterface.Update(stu);
        System.out.println("zi9");

        }

}
