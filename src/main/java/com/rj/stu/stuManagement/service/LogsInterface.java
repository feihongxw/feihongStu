package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Logs;
import com.rj.stu.stuManagement.entity.Sqls;
import org.springframework.stereotype.Service;

@Service
public interface LogsInterface {
    boolean add(Logs logs);
    boolean update(Logs logs);
    boolean del(Integer id);
}
