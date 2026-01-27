package com.rj.stu.stuManagement.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.excel.util.StringUtils;
import com.mchange.v2.log.LogUtils;
import com.rj.stu.stuManagement.UploadFile.FileService;
import com.rj.stu.stuManagement.anontation.Bak4All;
import com.rj.stu.stuManagement.anontation.Bak4Student;
import com.rj.stu.stuManagement.anontation.CaptureSql;
import com.rj.stu.stuManagement.anontation.Log;
import com.rj.stu.stuManagement.entity.BakAll;
import com.rj.stu.stuManagement.entity.Student;
import com.rj.stu.stuManagement.entity.StudentBak;
import com.rj.stu.stuManagement.redis.RedisUtils;
import com.rj.stu.stuManagement.service.StuInterface;
import com.rj.stu.stuManagement.service.UserInterface;
import com.rj.stu.stuManagement.utils.PasswordUtils;
import com.rj.stu.stuManagement.utils.StudentUtils;
import com.rj.stu.stuManagement.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

//@Controller
@RequestMapping("/auth") // 统一前缀更规范
public class AuthStuController {
    @Autowired
    private FileService fileService;

    @Autowired
    private StuInterface stuInterface;

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private UserInterface userInterface;

    /**
     * 登录页面（无需认证）
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "redirect", required = false) String redirectUrl,
                            Model model) {
        model.addAttribute("redirectUrl", redirectUrl); // 用于登录后跳转
        model.addAttribute("msg", ""); // 避免 null
        model.addAttribute("student", new Student());
        return "auth/login"; // 建议模板放入auth目录
    }

    /**
     * 登录处理（安全增强版）
     */
    @PostMapping("/doLogin")
    //@SaCheckLimit(value = "login", time = 60, count = 5, msg = "尝试过于频繁，请稍后再试") // 限流
    public String doLogin(
            @RequestParam String sname,
            @RequestParam String spwd,
            @RequestParam(required = false) String redirectUrl,
            RedirectAttributes redirectAttributes) {

        Student student = stuInterface.selectBySname(sname);
        if (student == null || !PasswordUtils.checkPassword(spwd, student.getSpwd())) {
            redirectAttributes.addFlashAttribute("msg", "用户名或密码错误");
            return "redirect:/auth/login" + (redirectUrl != null ? "?redirect=" + URLEncoder.encode(redirectUrl) : "");
        }

        // Sa-Token登录（设备维度隔离）
        StpUtil.login(student.getSno(), "PC");

        // 记录登录日志（可选）
        //记录登录日志LogUtils.loginLog(student.getSno(), IpUtils.getRequestIp());
        List<Student> studentList = stuInterface.QuertAll();
        // 智能跳转：优先返回原请求页面
        return "redirect:" + (StringUtils.isEmpty(redirectUrl) ? "/auth/list" : redirectUrl);
    }
    @GetMapping("/list")
    public String listStudents(
            @RequestParam(required = false) String sname,
            @RequestParam(required = false) String sage,
            @RequestParam(required = false) String saddress,
            Model model) {

        // 1. Sa-Token 登录验证 - 如果没有登录则重定向到登录页
        if(!StpUtil.isLogin()) {
            return "redirect:/auth/login";
        }

        // 2. Sa-Token 获取当前登录用户信息
        Object loginId = StpUtil.getLoginId(); // 获取登录ID
        String loginType = StpUtil.getLoginType(); // 登录类型（可选）
        model.addAttribute("loginUser", StpUtil.getSession().get("user")); // 可根据你的用户存储方式调整

        // 3. 参数处理
        sname = (sname == null || sname.trim().isEmpty()) ? null : sname;

        int  sages = 0; // 默认值
        // 安全处理 null 和空字符串
        if (sage != null && !sage.trim().isEmpty()) {
            try {
                sages = Integer.parseInt(sage);
            } catch (NumberFormatException e) {
                // 无效数字的处理（保持默认值或抛出异常）
                throw new IllegalArgumentException("Invalid sage parameter: " + sage);
            }
        }
        saddress = (saddress == null || saddress.trim().isEmpty()) ? null : saddress;

        ModelAndView modelAndView = new ModelAndView();
        List<Student> studentList = stuInterface.QuertByContion(sname,sages,saddress);

        model.addAttribute("students", studentList);


        return "auth/list";
    }
    @RequestMapping(value = "/delete/{sno}", method = {RequestMethod.POST, RequestMethod.DELETE})
    public String deleteStudent(@PathVariable Integer sno,
                                HttpServletRequest request,
                                RedirectAttributes redirectAttributes) {

        // 1. 验证登录
        if(!StpUtil.isLogin()) {
            redirectAttributes.addFlashAttribute("error", "请先登录");
            return "redirect:/auth/login";
        }

        // 2. 防止删除管理员
        if(sno == 1) {
            redirectAttributes.addFlashAttribute("error", "管理员账户不可删除");
            return "redirect:/auth/list";
        }

        // 3. 执行删除操作
        try {
            // 删除Redis缓存
            redisUtils.remove("stu:" + sno);
            // 删除数据库记录
            stuInterface.Del(sno);
            // 删除关联文件
            fileService.deleteByOwnerId(sno);

            // 4. 获取来源页面（保留查询参数）
            String referer = request.getHeader("Referer");
            redirectAttributes.addFlashAttribute("success", "删除成功");
            return "redirect:" + (referer != null ? referer : "/auth/list");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "删除失败: " + e.getMessage());
            return "redirect:/auth/list";
        }
    }
    @GetMapping("/editPage/{sno}")
    public String editPage(@PathVariable Integer sno,
                           Model model,
                           RedirectAttributes redirectAttributes) {

        // 1. 登录验证
        if(!StpUtil.isLogin()) {
            redirectAttributes.addFlashAttribute("error", "请先登录");
            return "redirect:/auth/login";
        }

        // 2. 获取学生数据
        try {
            Student student = stuInterface.selectByPrimaryKey(sno);
            if(student == null) {
                redirectAttributes.addFlashAttribute("error", "学生不存在");
                return "redirect:/auth/list";
            }

            // 3. 直接返回编辑视图（不要重定向！）
            model.addAttribute("student", student);
            return "auth/editPage"; // 对应模板路径

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "加载失败: " + e.getMessage());
            return "redirect:/auth/list";
        }
    }
    @PostMapping("/update")
    public String update(Student student) {
        stuInterface.Update(student);
        return "redirect:/auth/list";
    }
    @GetMapping("/resetPasswordPage")
    public String resetPassword() throws IOException {
        return  "redirect:/auth/resetPwdPage";

    }

    @PostMapping("/updatePwd")
    public String updatePwd(Student student) {
        Student studentQery=stuInterface.selectBySname(student.getSname());
        if(studentQery==null){
            return "redirect:/auth/resetPasswordPages";
        }
        studentQery.setSpwd(student.getSpwd());
        studentQery=StudentUtils.getShowSpwd(studentQery);
        stuInterface.UpdatePwd(studentQery);
        return "redirect:/auth/login";
    }
}
