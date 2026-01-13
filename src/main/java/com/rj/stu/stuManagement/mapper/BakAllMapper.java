package com.rj.stu.stuManagement.mapper;

import com.rj.stu.stuManagement.entity.BakAll;
import com.rj.stu.stuManagement.entity.BakAllWithBLOBs;

import java.util.Map;

public interface BakAllMapper {
    int insert(Map<String,String> map);
}