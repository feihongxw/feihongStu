package com.rj.stu.stuManagement.mapper;

import com.rj.stu.stuManagement.entity.Logs;
import com.rj.stu.stuManagement.entity.Logs4;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 非mybatis逆向工具生成，也没有对应的mapper.xml,sql使用注解在此类中写
 */
public interface Logs4Mapper {
    @Select("select * from logs4 where endtime<#{date} and type='test' limit 10")
    List<Logs4> queryByEndTime(@Param("date") Date date);

    @Update({"<script>update logs4 set type='test1' where id in " +
            "   <foreach collection=\"list\" item=\"item\" index=\"index\" separator=\",\" open=\"(\" close=\")\">\n" +
            "      #{item.id}\n" +
            "   </foreach>" +
            "</script>"
    })
    boolean updateById(List<Map<String, Integer>> lists);
}