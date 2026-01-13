package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.mapper.BakAllMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class BakAllImpl implements BakAllInterface{
    @Autowired
    private BakAllMapper bakAllMapper;
    @Override
    public boolean add(Map<String,String> map) {
        int i=bakAllMapper.insert(map);
        if (i>0){
            return true;
        }else {
            return false;
        }

    }
}
