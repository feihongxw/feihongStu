package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Img;
import com.rj.stu.stuManagement.entity.User;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserInterface {


    List<User> findUserWithCompany();

    List<User> findUserByCompanyId(Integer companyId);

}
