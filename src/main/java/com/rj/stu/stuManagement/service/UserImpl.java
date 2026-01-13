package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.User;
import com.rj.stu.stuManagement.mapper.BakAllMapper;
import com.rj.stu.stuManagement.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserImpl implements UserInterface{
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<User> findUserWithCompany() {
        return userMapper.findUserWithCompany();
    }

    @Override
    public List<User> findUserByCompanyId(Integer companyId) {
        return userMapper.findUserByCompanyId(companyId);
    }
}
