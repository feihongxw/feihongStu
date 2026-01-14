package com.rj.stu.stuManagement;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@MapperScan("com.rj.stu.stuManagement.mapper")
@MapperScan("com.rj.stu.stuManagement.excelinout")
@Slf4j
//@EnableAsync
@EnableAspectJAutoProxy(exposeProxy = true)
public class StuManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(StuManagementApplication.class, args);
		System.out.println("StuManagementApplication---------------------------------");
		log.info("StuManagementApplication---------------------------------log");

	}

}
