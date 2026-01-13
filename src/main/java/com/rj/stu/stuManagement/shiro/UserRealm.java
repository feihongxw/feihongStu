package com.rj.stu.stuManagement.shiro;

import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.service.StuInterface;
import org.apache.catalina.User;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;

public class UserRealm extends AuthorizingRealm {
    @Autowired
    private StuInterface stuInterface;
    //授权
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principalCollection) {
        System.out.println("执行了=》授权doGetAuthorizationInfo");
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();
       // info.addStringPermission("student:addPage");

        //拿到当前登录的这个对象
        Subject subject = SecurityUtils.getSubject();
        Student student = (Student) subject.getPrincipal();//拿到User对象

        //设置当前用户的权限
        info.addStringPermission(student.getQx());
        return info;
    }

    //认证
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authenticationToken) throws AuthenticationException {
        System.out.println("执行了=》认证doGetAuthorizationInfo");
        UsernamePasswordToken userToken = (UsernamePasswordToken) authenticationToken;
        String sname=userToken.getUsername();
        String spwd=((UsernamePasswordToken) authenticationToken).getPassword().toString();
        Student student=stuInterface.selectBySname(sname);


        if(student==null){
            return null;//抛出异常：UnknownAccountException
        }
        String password = student.getSpwd();
        //密码认证，shiro做
        return new SimpleAuthenticationInfo(student.getSpwd(),password,"");

    }
}
