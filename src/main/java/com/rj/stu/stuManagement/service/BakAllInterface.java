package com.rj.stu.stuManagement.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface BakAllInterface {
    boolean add(Map<String,String> map);
}
