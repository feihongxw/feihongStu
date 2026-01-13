package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Img;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public interface ImgInterface {
    boolean add(Img img);
    Img selectByPrimaryKey(Integer id);
}
