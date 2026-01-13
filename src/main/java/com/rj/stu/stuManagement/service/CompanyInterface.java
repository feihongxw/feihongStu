package com.rj.stu.stuManagement.service;

import com.rj.stu.stuManagement.entity.Company;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Service;

@Service
public interface CompanyInterface {
    Company findCompanyById(Integer companyId);


    Company findCompanyWithUserById(Integer companyId);
    
}
