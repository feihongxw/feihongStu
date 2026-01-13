package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Sqls;
import com.rj.stu.stuManagement.mapper.SqlsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SqlsImpl implements  SqlsInterface{
    @Autowired
    private SqlsMapper sqlsMapper;
    @Override
    public boolean add(Sqls sqls) {
        int i=sqlsMapper.insert(sqls);
        if (i>0){
            return true;
        }else {
            return false;
        }

    }

    @Override
    public List<Sqls> selectByOperatorType(String type, String operator) {
        List<Sqls> list=sqlsMapper.selectByOperatorType(type,operator);
        return list;
    }
}
