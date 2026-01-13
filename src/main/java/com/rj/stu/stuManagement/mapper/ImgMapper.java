package com.rj.stu.stuManagement.mapper;

import com.rj.stu.stuManagement.entity.Img;

public interface ImgMapper {

    int insert(Img record);

    Img selectByPrimaryKeys(Integer id);


}