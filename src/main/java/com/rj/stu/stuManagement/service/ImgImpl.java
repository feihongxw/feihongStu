package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Img;
import com.rj.stu.stuManagement.mapper.BakAllMapper;
import com.rj.stu.stuManagement.mapper.ImgMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ImgImpl implements ImgInterface{
    @Autowired
    private ImgMapper imgMapper;
    @Override
    public boolean add(Img img) {
        int i=imgMapper.insert(img);
        if (i>0){
            return true;
        }else {
            return false;
        }

    }

    @Override
    public Img selectByPrimaryKey(Integer id) {
        Img img=imgMapper.selectByPrimaryKeys(id);
        return img;
    }
}
