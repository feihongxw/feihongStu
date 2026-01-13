package com.rj.stu.stuManagement.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
@Service
public interface StuBakInterface {
    boolean add(String type, List<Map<String,String>> list);
}
