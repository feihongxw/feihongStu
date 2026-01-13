package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Logs;
import com.rj.stu.stuManagement.entity.Logs4;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public interface Logs4Interface {
    List<Logs4> queryByEndTime( Date date);
    boolean updateById(List<Map<String,Integer>> list);
}
