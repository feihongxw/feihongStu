package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Img;
import com.rj.stu.stuManagement.entity.Logs4;
import com.rj.stu.stuManagement.mapper.ImgMapper;
import com.rj.stu.stuManagement.mapper.Logs4Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class Logs4Impl implements Logs4Interface{
    @Autowired
    private Logs4Mapper logs4Mapper;

    @Override
    public List<Logs4> queryByEndTime(Date date) {
        List<Logs4> list=logs4Mapper.queryByEndTime(date);
        return list;
    }

    @Override
    public boolean updateById(List<Map<String, Integer>> list) {
        return logs4Mapper.updateById(list);
    }
}
