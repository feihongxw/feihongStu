package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Sqls;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface SqlsInterface {
    boolean add(Sqls sqls);
    List<Sqls> selectByOperatorType(String type,String operator);
}
