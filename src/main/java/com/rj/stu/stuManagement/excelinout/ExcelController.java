package com.rj.stu.stuManagement.excelinout;

import com.alibaba.excel.EasyExcel;
import com.rj.stu.stuManagement.anontation.Log;
import com.rj.stu.stuManagement.easyExcel.ExcelDataListener;
import com.rj.stu.stuManagement.easyExcel.ExcelImportService;
import com.rj.stu.stuManagement.utils.Service4All;
import com.rj.stu.stuManagement.utils.SnowflakeIdGenerator;
import com.rj.stu.stuManagement.utils.Utils;
import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/excel")
@Slf4j
public class ExcelController {

    @Autowired
    private ExcelService excelService;
    @Autowired
    private ExcelImporter excelImporter;
    @Autowired
    private Service4All service4All;

    @Autowired
    private ExcelImportService excelImportService; // 改为小驼峰命名规范

    @GetMapping("/export")
    @UtimeAnnotation(add = true, tname = Utils.TABLENAME_EXCEL_DATA, type = Utils.TYPESELECT, describe = "exportExcel,导出数据")
    public void exportExcel(@RequestParam(defaultValue = "excel_data") String tname,HttpServletResponse response,RedirectAttributes redirectAttributes) throws Exception {
        try {
            service4All.exportExcel4ThreadAq(response,tname);//TODO 存在OOM
            redirectAttributes.addFlashAttribute("message", "数据导出成功！📥");
            redirectAttributes.addFlashAttribute("alertType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "导出失败: " + e.getMessage());
            redirectAttributes.addFlashAttribute("alertType", "danger");
        }
    }

    @PostMapping("/import")
    @UtimeAnnotation(add = true, tname = Utils.TABLENAME_EXCEL_DATA, type = Utils.TYPEINSERT, describe = "importExcel,excel导入插入数据，data_id重复则更新")
    public String importExcel(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) throws Exception {


        try {
           // long startTime = System.currentTimeMillis();
            StopWatch stopWatch=new StopWatch();
            stopWatch.start();
            //已对数据做去重操作：根据data_id字段是否一致，一致更新其他数据，否则，重新插入一条
            //excelService.importExcelJb(file);//导入大文件excel oom
            //excelImporter.importExcelJb(file);//有事务问题 TODO
            SnowflakeIdGenerator idGenerator = new SnowflakeIdGenerator(1, 1); // ID生成器
            String flId="excelBatchInsert"+idGenerator.nextId();
            EasyExcel.read(file.getInputStream())
                    .head(ExcelData.class)
                    .registerReadListener(new ExcelDataListener(excelImportService, 5000,flId))
                    .sheet()
                    .doRead();
            // excelImportService.getActualCount() 方法查询的是全表数据，可以加个字段标识，某次插入都是一个值，查询的时候传入此方法
            log.info("导入完成，实际插入：{}条", excelImportService.getActualCount(flId));

            stopWatch.stop();
           // long duration = System.currentTimeMillis() - startTime;
            redirectAttributes.addFlashAttribute("message", "数据导入成功！耗时"+stopWatch.getTotalTimeMillis()+"ms✅");
            redirectAttributes.addFlashAttribute("alertType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "导入失败: " + e.getMessage());
            redirectAttributes.addFlashAttribute("alertType", "danger");
        }
        return "redirect:/"; // 返回首页（带提示）
    }

    @GetMapping("/generate")
    @UtimeAnnotation(add = true, tname = Utils.TABLENAME_EXCEL_DATA, type =  Utils.TYPEINSERT, describe = "generateTestData,批量插入")
    public String generateTestData(@RequestParam(defaultValue = "100") int count,RedirectAttributes redirectAttributes) {

        try {
            long startTime = System.currentTimeMillis();
            //excelService.generateTestDataPl(count);
            SnowflakeIdGenerator idGenerator = new SnowflakeIdGenerator(1, 1); // ID生成器
            String flId="randomInsert"+idGenerator.nextId();
            excelService.insertMillionData(count,flId);
            long duration = System.currentTimeMillis() - startTime;
            System.out.println("=====================耗时："+duration+"ms");
            //redirectAttributes.addFlashAttribute("message", "生成 " + count + " 条测试数据成功！🎉");
            redirectAttributes.addFlashAttribute(
                    "message",
                    String.format("成功生成 %d 条数据（用时 %d ms）！", count, duration)
            );
            // redirectAttributes.addFlashAttribute("alertType", "success");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "生成失败: " + e.getMessage());
            redirectAttributes.addFlashAttribute("alertType", "danger");
        }
        return "redirect:/";



    }


}