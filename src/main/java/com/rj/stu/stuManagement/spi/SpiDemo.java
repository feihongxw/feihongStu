package com.rj.stu.stuManagement.spi;

import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.service.StuInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ServiceLoader;

//@Component
public class SpiDemo {

    @Autowired
    private StuInterface stuInterface;
    /**
     * 更新name的age+1
     */
    @PostConstruct
    public void initupdate4stu(){

        ServiceLoader<Service4Spi> service=ServiceLoader.load(Service4Spi.class);
        service.forEach(service4Spi -> service4Spi.execute(stuInterface));

    }
}
