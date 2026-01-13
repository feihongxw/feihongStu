package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Logs;
import com.rj.stu.stuManagement.mapper.LogsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LogsImpl implements LogsInterface{
    @Autowired
    private LogsMapper logsMapper;
    @Override
    public boolean add(Logs logs) {
        int i=logsMapper.insert(logs);
        if (i>0){
            return true;
        }
        return false;
    }

    @Override
    public boolean update(Logs logs) {
        int i= logsMapper.updateByPrimaryKeySelective(logs);
        if (i>0){
            return true;
        }
        return false;
    }


    @Override
    public boolean del(Integer id) {
        int i= logsMapper.deleteByPrimaryKey(id);
        if (i>0){
            return true;
        }
        return false;
    }
}
