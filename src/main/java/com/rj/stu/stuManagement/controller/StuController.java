package com.rj.stu.stuManagement.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.rj.stu.stuManagement.UploadFile.FileService;
import com.rj.stu.stuManagement.anontation.*;
import com.rj.stu.stuManagement.entity.*;
import com.rj.stu.stuManagement.redis.RedisUtils;
import com.rj.stu.stuManagement.service.*;
import com.rj.stu.stuManagement.utils.PasswordUtils;
import com.rj.stu.stuManagement.utils.StudentUtils;
import com.rj.stu.stuManagement.utils.Utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Controller
public class StuController {
    @Autowired
    private  FileService fileService;

    @Autowired
    private StuInterface stuInterface;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    UserInterface userInterface;

    @GetMapping("/addFile")
    public ModelAndView addFile() {

        return new ModelAndView("files");
    }
    @GetMapping("/login")
    public ModelAndView login(@RequestParam(value = "redirect", required = false) String redirectUrl,Model model) {
        model.addAttribute("redirectUrl", redirectUrl); // 用于登录后跳转
        model.addAttribute("student", new Student());
        return new ModelAndView("login", "stumodel", model);
    }

    //    登陆
    @RequestMapping("/toLogin")
    public ModelAndView tologin(HttpServletRequest request, Model model) {
        String sname = request.getParameter("sname");
        String spwd = request.getParameter("spwd");
        ModelAndView modelAndView = new ModelAndView();
        Student student=stuInterface.selectBySname(sname);
        if(student==null){

            model.addAttribute("stumodel", model);
            model.addAttribute("student", new Student());
            modelAndView.addObject("msg", "用户名或者密码错误");
            modelAndView.setViewName("login");
            return modelAndView;
        }

        if(PasswordUtils.checkPassword(spwd,student.getSpwd())){
                List<Student> studentList = stuInterface.QuertAll();
                studentList = StudentUtils.getShowSpwd(studentList);
                modelAndView.addObject("students", studentList);
                modelAndView.setViewName("Display");
        }else {
            model.addAttribute("stumodel", model);
            model.addAttribute("student", new Student());
            modelAndView.addObject("msg", "用户名或者密码错误");
            modelAndView.setViewName("login");
        }
        // Sa-Token登录（设备维度隔离）
        StpUtil.login(student.getSno(), "PC");
        return modelAndView;
    }


    //    查询
    @RequestMapping("/Display")
    public ModelAndView Display(HttpServletRequest hr, Model model) throws IOException {
        if(!StpUtil.isLogin()) {
            return new ModelAndView("redirect:/login");
        }
        StpUtil.checkLogin();

        // 2. Sa-Token 获取当前登录用户信息
        Object loginId = StpUtil.getLoginId(); // 获取登录ID
        String loginType = StpUtil.getLoginType(); // 登录类型（可选）
        model.addAttribute("loginUser", StpUtil.getSession().get("user")); // 可根据你的用户存储方式调整
        String sname=hr.getParameter("sname");
        sname = (sname == null || sname.trim().isEmpty()) ? null : sname;
        String sageParam = hr.getParameter("sage"); // 先获取参数值
        int sage = 0; // 默认值
       // 安全处理 null 和空字符串
        if (sageParam != null && !sageParam.trim().isEmpty()) {
            try {
                sage = Integer.parseInt(sageParam);
            } catch (NumberFormatException e) {
                // 无效数字的处理（保持默认值或抛出异常）
                throw new IllegalArgumentException("Invalid sage parameter: " + sageParam);
            }
        }
        String saddress=hr.getParameter("saddress");
        saddress = (saddress == null || saddress.trim().isEmpty()) ? null : saddress;
        ModelAndView modelAndView = new ModelAndView();
        //List<Student> studentList = stuInterface.QuertAll();
        List<Student> studentList = stuInterface.QuertByContion(sname,sage,saddress);
        studentList = StudentUtils.getShowSpwd(studentList);
        modelAndView.addObject("students", studentList);
        modelAndView.setViewName("Display");
        return modelAndView;
    }

    //    删除
    @RequestMapping("/del")
    @Log(type = Utils.TYPEDEL, tname = Utils.TABLENAME_STU, describe = Utils.TYPEDEL + Utils.TABLENAME_STU, id = Utils.TABLENAME_STU_KEY)
    @Bak4Student(type = StudentBak.BAKTYPE_DEL)
    @Bak4All(tname = Utils.TABLENAME_STU, type = Utils.TYPEDEL, keyid = Utils.TABLENAME_STU_KEY, insertValus = BakAll.BAKALL4STU,dygx = BakAll.BAKALL4STU20)
    @CaptureSql
    public ModelAndView del(HttpServletRequest request) {
        if(!StpUtil.isLogin()) {
            return new ModelAndView("redirect:/login");
        }
        int sno = Integer.parseInt(request.getParameter("sno"));
        if(sno==1){
            //admin用户禁止删除
            return new ModelAndView("redirect:/Display");
        }
        String id = "stu:" + sno;
        //查询缓存中是否存在，若存在则删除redisUtils.remove(id)方法中有先判断是否存在
        //redisUtils.remove(id);
        stuInterface.Del(sno);
        fileService.deleteByOwnerId(sno);
        return new ModelAndView("redirect:/Display");
    }


    //    新增
    @GetMapping("/addPage")
    public ModelAndView addPage(Model model) {
        model.addAttribute("student", new Student());
        return new ModelAndView("add");
    }

    @PostMapping("/add")
    //@Log(type = Utils.TYPEINSERT, tname = Utils.TABLENAME_STU, describe = Utils.TYPEINSERT + Utils.TABLENAME_STU, id = Utils.TABLENAME_STU_KEY)
    public ModelAndView add(Student student) {
        StudentUtils.getShowSpwd(student);
        stuInterface.Add(student);
        return new ModelAndView("redirect:/login");
    }
    //附件页面
    @GetMapping("/detail")
    public ModelAndView detail(HttpServletRequest request, RedirectAttributes redirectAttributes,Model model) {
        redirectAttributes.addFlashAttribute("sno", request.getParameter("sno"));
        if(!StpUtil.isLogin()) {
            return new ModelAndView("redirect:/login");
        }
        return new ModelAndView("redirect:/files");
    }
    //    更新
    @GetMapping("/sendsno")
    public ModelAndView sendsno(HttpServletRequest request, Model model) throws IOException {

        if(!StpUtil.isLogin()) {
            return new ModelAndView("redirect:/login");
        }
        int sno = Integer.parseInt(request.getParameter("sno"));
        Student student = stuInterface.selectByPrimaryKey(sno);
        model.addAttribute("student", student);
        return new ModelAndView("Edit");
    }
    @PostMapping("/update")
    public ModelAndView update(Student student) {
        stuInterface.Update(student);
        if(!StpUtil.isLogin()) {
            return new ModelAndView("redirect:/login");
        }
        return new ModelAndView("redirect:/Display");
    }

    @GetMapping("/resetPassword")
    public ModelAndView resetPassword(HttpServletRequest request, Model model) throws IOException {
        return new ModelAndView("updatePwd");
    }

    @PostMapping("/updatePwd")
    public ModelAndView updatePwd(Student student) {
        ModelAndView modelAndView = new ModelAndView();
       Student studentQery=stuInterface.selectBySname(student.getSname());
        if(studentQery==null){
            modelAndView.addObject("error", "用户不存在");
            return new ModelAndView("redirect:/resetPassword");
        }
        studentQery.setSpwd(student.getSpwd());
        studentQery=StudentUtils.getShowSpwd(studentQery);
        stuInterface.UpdatePwd(studentQery);
        return new ModelAndView("redirect:/login");
    }

}
