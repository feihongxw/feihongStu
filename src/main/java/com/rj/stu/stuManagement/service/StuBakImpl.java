package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.mapper.StudentBakMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
@Service
public class StuBakImpl implements StuBakInterface{
    @Autowired
    private StudentBakMapper studentBakMapper;
    @Override
    public boolean add(String type, List<Map<String, String>> list) {
        int i=studentBakMapper.add(type,list);
        if (i>0){
            return true;
        }else {
            return false;
        }

    }
}
