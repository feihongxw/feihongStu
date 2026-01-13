package com.rj.stu.stuManagement.quartz;

import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {
    JobDetail jobDetail=null;
    @Bean
    public JobDetail updateSpwdJobDetail(){
        jobDetail= JobBuilder.newJob(UpdateSpwdJob.class).storeDurably().build();
        return jobDetail;
    }
    @Bean
    public JobDetail updateSpwd1JobDetail(){
        jobDetail= JobBuilder.newJob(UpdateSpwdJob1.class).storeDurably().build();
        return jobDetail;
    }
    @Bean
    public Trigger updateSpwdTrigger(){
        ScheduleBuilder scheduleBuilder= CronScheduleBuilder.cronSchedule("32 12 12 * * ?");
        return TriggerBuilder.newTrigger().forJob(updateSpwdJobDetail()).withSchedule(scheduleBuilder).build();

    }
    @Bean
    public Trigger updateSpwd1Trigger(){
        ScheduleBuilder scheduleBuilder= CronScheduleBuilder.cronSchedule("30 12 12 * * ?");
        return TriggerBuilder.newTrigger().forJob(updateSpwd1JobDetail()).withSchedule(scheduleBuilder).build();

    }


}