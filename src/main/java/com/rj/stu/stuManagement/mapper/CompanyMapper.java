package com.rj.stu.stuManagement.mapper;

import com.rj.stu.stuManagement.entity.Company;
import org.apache.ibatis.annotations.Many;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

/**
 * 非mybatis逆向工具生成，也没有对应的mapper.xml,sql使用注解在此类中写
 */
public interface CompanyMapper {
    @Select("select * from company where companyId = #{companyId}")
    Company findCompanyById(Integer companyId);

    @Select("SELECT * FROM company WHERE companyId=#{companyId}")
    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "companyName", column = "companyname"),
            @Result(property = "users", column = "id",
                    many = @Many(select = "com.rj.stu.stuManagement.mapper.UserMapper.findUserByCompanyId"))})
    Company findCompanyWithUserById(Integer companyId);

}