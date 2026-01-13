package com.rj.stu.stuManagement.spi;

import com.rj.stu.stuManagement.service.StuInterface;
import org.springframework.stereotype.Component;

@Component
public interface Service4Spi {
    void execute(StuInterface stuInterface);
}
