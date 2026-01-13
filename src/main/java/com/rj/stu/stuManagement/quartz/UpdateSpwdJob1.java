package com.rj.stu.stuManagement.quartz;

import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.entity.StudentBak;
import com.rj.stu.stuManagement.service.StuBakInterface;
import com.rj.stu.stuManagement.service.StuInterface;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UpdateSpwdJob1 extends QuartzJobBean {
    @Autowired
    private StuInterface stuInterface;
    @Autowired
    private StuBakInterface stuBakInterface;
    @Override
    protected void executeInternal(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        Long st=System.currentTimeMillis();
        List<Student> list = stuInterface.QuertAll();
        List<Map<String,String>> mapList=new ArrayList<>();
        if (list.size()>0){
            for (Student stu:list){
                Map<String,String> map=new HashMap<>();
                String spwd=stu.getSpwd();
                map.put("sno",stu.getSno()+"");
                map.put("spwd","123456");
                mapList.add(map);
                if(mapList.size()>500){
                    stuBakInterface.add(StudentBak.BAKTYPE_UPDATE_BATCH,mapList);
                    stuInterface.BatchUpdateSpwd(mapList);
                    mapList.clear();
                }

            }
        }
        if (mapList.size()>0){
            stuBakInterface.add(StudentBak.BAKTYPE_UPDATE_BATCH,mapList);
            stuInterface.BatchUpdateSpwd(mapList);
            mapList.clear();
        }
        Long et=System.currentTimeMillis();
        System.out.println("111111111111耗时"+(et-st)/1000+"秒");

    }
}
