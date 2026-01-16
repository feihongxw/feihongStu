package com.rj.stu.stuManagement.utils;

import com.rj.stu.stuManagement.entity.Sqls;
import com.rj.stu.stuManagement.service.SqlsInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Date;

@Component
public class SqlsUtils {
    @Autowired
    private SqlsInterface sqlsInterface;
    public static SqlsUtils sqlsUtils;
    @PostConstruct
    public void init(){
        sqlsUtils=this;
        sqlsUtils.sqlsInterface=this.sqlsInterface;
    }
    public void  add(String sql,String operator){
        //sql=Utils.getSql(sql);//SqlsInterceptor使用此方法
        if(!sql.contains("sqls")){//sqls为表名，防止循环插入数据
            Sqls sqls=new Sqls();
            sqls.setSqldesc(sql);
            sqls.setSqltime(new Date());
            sqls.setType(Utils.getType(sql));
            sqls.setOperator(operator);
            sqlsInterface.add(sqls);

        }

    }
}
