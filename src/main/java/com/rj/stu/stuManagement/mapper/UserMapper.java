package com.rj.stu.stuManagement.mapper;

import com.rj.stu.stuManagement.entity.Logs4;
import com.rj.stu.stuManagement.entity.User;
import org.apache.ibatis.annotations.*;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 非mybatis逆向工具生成，也没有对应的mapper.xml,sql使用注解在此类中写
 */
public interface UserMapper {
    @Select("select * from user")
    @Results(
            @Result(property = "company",
                    column = "companyid",
                    one = @One(select = "com.rj.stu.stuManagement.mapper.CompanyMapper.findCompanyById")))
    List<User> findUserWithCompany();

    @Select("select * from user where companyId = #{companyId}")
    List<User> findUserByCompanyId(Integer companyId);


}