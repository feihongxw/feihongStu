package com.rj.stu.stuManagement.shiro;

import at.pollux.thymeleaf.shiro.dialect.ShiroDialect;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;
//@Configuration  //注释掉方便登陆
public class ShiroConfig  {
    /*下面三个对应的三大核心对象，配的时候倒着配，先创建对象，在接管，后连到前端*/

    //ShiroFilterFactoryBean:3
    /*这里同样可以使用之前的方法，在DefaultWebSecurityManager前加@Qualifier("方法名")
     * 但是名字太长了，所以还可以使用另外一种方式进行绑定，这就需要修改DefaultWebSecurityManager这个的Bean。添加别名
     * */
    @Bean
    public ShiroFilterFactoryBean getShiroFilterFactoryBean(@Qualifier("securityManger") DefaultWebSecurityManager defaultWebSecurityManager){
        ShiroFilterFactoryBean bean = new ShiroFilterFactoryBean();
        //设置安全管理器
        bean.setSecurityManager(defaultWebSecurityManager);
        //添加shiro的内置过滤器
        /*
         * anon：无需认证就可以访问
         * authc：必须认证了才能访问
         * user：必须拥有记住我功能才能用
         * perms：拥有对某个资源的权限才能访问
         * role：拥有某个角色权限才能访问
         * */
        Map<String, String> filterMap = new LinkedHashMap<>();

        filterMap.put("/add","authc");
        filterMap.put("/update","authc");

        //授权：正常情况下，没有授权会跳转到未授权页面。
        filterMap.put("/addPage","perms[admin]");//perms固定
        filterMap.put("/sendsno","perms[admin]");//perms固定
        filterMap.put("/del","perms[admin]");//perms固定
       // filterMap.put("/sendsno","perms[student:sendsno]");

        bean.setFilterChainDefinitionMap(filterMap);



        //设置登录的请求
        bean.setLoginUrl("/login");

        //设置未授权页面
        bean.setUnauthorizedUrl("/noauth");

        return bean;
    }

    //DefaultWebSecurityManager：2
    /*public DefaultWebSecurityManager getDefaultWebSecurityManager(UserRealm userRealm){
    这个没有把下面的方法绑定过来
    */
    @Bean(name = "securityManger")
    public DefaultWebSecurityManager getDefaultWebSecurityManager(@Qualifier("userRealm") UserRealm userRealm){
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        //关闭UserRealm
        securityManager.setRealm(userRealm);
        return securityManager;

    }

    //创建realm对象；需要自定义类:1
    @Bean
    public UserRealm userRealm(){
        return new UserRealm();
    }
    //这个之后我们写的类就被spring托管了

    //整合ShiroDialect：用来整合shiro和thymeleaf
    public ShiroDialect getShiroDialect(){
        return new ShiroDialect();
    }

}

