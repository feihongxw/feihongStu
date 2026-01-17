//package com.rj.stu.stuManagement.easyExcel;
//
//import com.alibaba.excel.EasyExcel;
//import com.rj.stu.stuManagement.excelinout.ExcelData;
//import com.rj.stu.stuManagement.utils.Utils;
//import com.rj.stu.stuManagement.utime.UtimeAnnotation;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.multipart.MultipartFile;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
//
//@Slf4j
//@RestController
//@RequestMapping("/excel")
//public class ExcelImportController {
//    @Autowired
//     private ExcelImportService excelImportService; // 改为小驼峰命名规范
//
//
//    @PostMapping("/import")
//    @UtimeAnnotation(add = true, tname = Utils.TABLENAME_EXCEL_DATA, type = Utils.TYPEINSERT, describe = "importExcel,excel导入插入数据，data_id重复则更新")
//    public String importExcel(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) throws Exception {
//
//
//        EasyExcel.read(file.getInputStream())
//                .head(ExcelData.class)
//                .registerReadListener(new ExcelDataListener(excelImportService, 5000))
//                .sheet()
//                .doRead();
//
//        log.info("导入完成，实际插入：" + excelImportService.getActualCount() + "条");
//        return "redirect:/"; // 返回首页（带提示）
//    }
//
//}
//
