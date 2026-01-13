package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Company;
import com.rj.stu.stuManagement.mapper.BakAllMapper;
import com.rj.stu.stuManagement.mapper.CompanyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CompanyImpl implements CompanyInterface{
    @Autowired
    private CompanyMapper companyMapper;


    @Override
    public Company findCompanyById(Integer companyId) {
        return companyMapper.findCompanyById(companyId);
    }

    @Override
    public Company findCompanyWithUserById(Integer companyId) {
        return companyMapper.findCompanyWithUserById(companyId);
    }
}
