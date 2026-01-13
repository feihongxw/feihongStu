package com.rj.stu.stuManagement.redis;

import com.rj.stu.stuManagement.entity.Logs4;
import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.service.Logs4Interface;
import com.rj.stu.stuManagement.service.StuInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class WarmUpData {
    @Autowired
    private StuInterface stuInterface;
    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private Logs4Interface logs4Interface;


    @PostConstruct // 构造函数之后执行
    public void init() {
        System.out.println("容器启动后执行");
        //startJob();
        //updateUseThreadPool();

    }

    public void startJob() {
        Long st = System.currentTimeMillis();
        List<Student> studentList = stuInterface.QuertAll();
        if (studentList.size() > 0) {
            for (Student student : studentList) {
                redisUtils.set("stu:" + student.getSno(), student, 10L, TimeUnit.MINUTES);
            }
        }
        Long et = System.currentTimeMillis();
        System.out.println("预热完成耗时" + (et - st) / 1000 + "秒");
    }

    public void updateUseThreadPool() {
        ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(5);
        scheduledExecutorService.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                List<Logs4> logs4List = logs4Interface.queryByEndTime(new Date());
                if (!logs4List.isEmpty() && logs4List.size() > 0) {
                    List<Map<String, Integer>> mapList = new ArrayList<>();
                    for (Logs4 logs4 : logs4List) {
                        Map<String, Integer> map = new HashMap<>();
                        map.put("id", logs4.getId());
                        mapList.add(map);
                    }
                    logs4Interface.updateById(mapList);
                    System.out.println("更新logs4表数据"+mapList.size()+"条");

                } else {
                    System.out.println("更新logs4表数据0条");

                }


            }
        }, 10, 10, TimeUnit.SECONDS);
    }

}
