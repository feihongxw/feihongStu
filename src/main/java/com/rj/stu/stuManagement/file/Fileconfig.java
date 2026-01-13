package com.rj.stu.stuManagement.file;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 资源映射路径
 */
@Configuration
public class Fileconfig  implements WebMvcConfigurer {

    @Configuration
    public class TextThymeleaf implements WebMvcConfigurer {
        //配置虚拟机
        @Override
        public void addResourceHandlers(ResourceHandlerRegistry registry){
//upload/**对外开放的路径
//addResourceHandlers()配置资源路径，指向资源所在的真实路径
            registry.addResourceHandler("/upload/**").addResourceLocations("file:D:\\work\\StuManagementFile");
        }
    }
}

