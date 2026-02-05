package com.rj.stu.stuManagement.UploadFile;

import com.rj.stu.stuManagement.utils.Utils;
import com.rj.stu.stuManagement.utime.UtimeAnnotation;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/files")
@Slf4j
public class FileController {
    private final FileService fileService;
    private final FileRepository fileRepository;
    private final FileServiceNew fileServiceNew;

    private final FileStorageService fileStorageService;//注入实列

    public FileController(FileService fileService, FileRepository fileRepository, FileServiceNew fileServiceNew, FileStorageService fileStorageService) {
        this.fileService = fileService;
        this.fileRepository = fileRepository;
        this.fileServiceNew = fileServiceNew;
        this.fileStorageService = fileStorageService;
    }

    /**
     * 上传文件
     */
    //@PostMapping("/uploadx")
    public String upload(MultipartFile file) {
        //只需要这一行代码即可上传成功
        fileStorageService.of(file).upload();
        return "redirect:/files";
    }


    // 显示文件上传页面和文件列表
    @GetMapping
    public String showFiles(@ModelAttribute("sno") String sno, Model model, RedirectAttributes redirectAttributes) {
        List<FileEntity> files;
        if (!sno.isEmpty()) {
            //查指定ownerid
            //files = fileService.findFilesByOwnerId(Integer.parseInt(sno));

            //查指定ownerid或者ownerid空的，自定义sql加排序
            //files=fileService.findByOwnerIdOrOwnerIdIsNull(Integer.parseInt(sno));

            //查指定ownerid或者ownerid空的，使用Specification的动态查询
            //files=fileService.getFilesByOwner(Integer.parseInt(sno));

            //查指定ownerid或者ownerid空的，使用Specification的动态查询,加排序
            files = fileService.findByOwnerIdOrNullWithOrder(Integer.parseInt(sno));
        } else {//存在问题，浏览器地址栏将sno参数去掉，就可以查询到所有数据 TODO
            files = fileService.getAllFiles();
        }
        redirectAttributes.addFlashAttribute("sno", sno);
        model.addAttribute("files", files);
        log.info("-------------------log--------------------------");
        return "files";

    }

    // 处理文件上传
    @PostMapping("/upload")
    @UtimeAnnotation(add = true, tname = Utils.TABLENAME_FILES, type = Utils.TYPEINSERT, describe = "uploadFile")
    public String uploadFile(RedirectAttributes redirectAttributes, @RequestParam("sno") String sno, @RequestParam("file") MultipartFile file, Model model, HttpServletRequest request) {
        try {
            if (sno.isEmpty()) {
                long startByte = 0;
                if (request.getHeader("Range") != null) {
                    startByte = Long.parseLong(request.getHeader("Range").split("=")[1].split("-")[0]);
                }
                fileService.uploadFile(file);
                //fileServiceNew.uploadFile(file,startByte);
            } else {
                fileService.uploadFile(file, sno);
            }
            redirectAttributes.addFlashAttribute("sno", sno);
            redirectAttributes.addFlashAttribute("success", "文件上传成功!");
            model.addAttribute("message", "File uploaded successfully!");
        } catch (IOException e) {
            model.addAttribute("message", "Failed to upload file: " + e.getMessage());
        }
        return "redirect:/files";
    }

    // 处理文件下载
    @GetMapping("/download/{id}")
    @UtimeAnnotation(add = true, tname = Utils.TABLENAME_FILES, type = Utils.TYPESELECT, describe = "downloadFile")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long id) throws IOException {
        try {
            // 1. 从数据库获取文件记录
            FileEntity fileEntity = fileRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("文件不存在（ID: " + id + "）"));

            // 2. 检查物理文件是否存在
            Path filePath = Paths.get(fileEntity.getFilePath());
            if (!Files.exists(filePath)) {
                throw new RuntimeException("文件已不存在于服务器: " + fileEntity.getFileName());
            }

            // 3. 准备资源
            Resource resource = new UrlResource(filePath.toUri());

            // 4. 处理中文文件名编码
            String encodedFileName = URLEncoder.encode(fileEntity.getFileName(), "UTF-8")
                    .replaceAll("\\+", "%20");

            // 5. 构建响应
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(
                            Files.probeContentType(filePath) != null ?
                                    Files.probeContentType(filePath) :
                                    "application/octet-stream"))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + encodedFileName + "\"")
                    .contentLength(fileEntity.getFileSize())
                    .body(resource);

        } catch (Exception e) {
            throw new RuntimeException("下载文件失败: " + e.getMessage(), e);
        }

    }

    @PostMapping("/delete/{id}")
    @UtimeAnnotation(add = true, tname = Utils.TABLENAME_FILES, type = Utils.TYPEDEL, describe = "deleteFile")
    public String deleteFile(@RequestParam("sno") String sno, @PathVariable Long id, RedirectAttributes redirectAttributes) throws IOException {
        if (sno.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "无主文件不可删除");
            return "redirect:/files";
        } else {
            fileService.deleteFileById(id);
        }
        redirectAttributes.addFlashAttribute("sno", sno);
        return "redirect:/files";

    }
}
