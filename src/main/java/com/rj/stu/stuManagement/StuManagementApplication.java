package com.rj.stu.stuManagement;

import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.spring.EnableFileStorage;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.rj.stu.stuManagement.mapper")
@MapperScan("com.rj.stu.stuManagement.excelinout")
@MapperScan("com.rj.stu.stuManagement.UploadFile")
@Slf4j
@EnableAspectJAutoProxy(exposeProxy = true)
@EnableTransactionManagement
@EnableFileStorage
public class StuManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(StuManagementApplication.class, args);
		System.out.println("StuManagementApplication---------------------------------");
		log.info("StuManagementApplication---------------------------------log");

	}

}
