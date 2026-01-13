package com.rj.stu.stuManagement.mapper;

import io.micrometer.core.instrument.util.StringUtils;
import org.apache.ibatis.jdbc.SQL;

import java.util.Map;

public class StudentSqlProvider {
        public String queryByCondition(Map<String, Object> params) {
            String sname = (String) params.get("sname");
            Integer sage = (Integer) params.get("sage");
            String address = (String) params.get("saddress");

            return new SQL() {{
                SELECT("*");
                FROM("stu");
                if (StringUtils.isNotBlank(sname)) {
                    WHERE("sname LIKE CONCAT('%', #{sname}, '%')");
                }
                if (sage != null && sage != 0) {  // 假设0表示不按年龄查询
                    WHERE("sage = #{sage}");
                }
                if (StringUtils.isNotBlank(address)) {
                    WHERE("saddress LIKE CONCAT('%', #{address}, '%')");
                }
            }}.toString();
        }
}
