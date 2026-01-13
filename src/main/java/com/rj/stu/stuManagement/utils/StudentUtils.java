package com.rj.stu.stuManagement.utils;

import com.rj.stu.stuManagement.entity.Student;

import java.util.List;

public class StudentUtils {
    public static String setShowSpwd(String spwd){
        return MD5Utils.convertMD5(spwd);
    }
    public static List<Student> getShowSpwd(List<Student> list){
        for(Student student:list){
            student.setSpwd(setShowSpwd(student.getSpwd()));
        }
        return list;
    }

    /**
     * 密码加密
     * @param student
     * @return
     */
    public static Student getShowSpwd(Student student){
        student.setSpwd(PasswordUtils.hashPassword(student.getSpwd()));
        return student;
    }
}
