package com.rj.stu.stuManagement.UploadFile;


import com.rj.stu.stuManagement.anontation.CaptureSql;
import com.rj.stu.stuManagement.anontation.Log;
import com.rj.stu.stuManagement.utils.Utils;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.apache.commons.codec.digest.DigestUtils;

import javax.transaction.Transactional;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class FileService {
    private final FileRepository4Mapper fileRepository4Mapper;
    @Value("${file.upload-dir}")
    private String uploadDir;

    private final FileRepository fileRepository;

    public FileService(FileRepository4Mapper fileRepository4Mapper, FileRepository fileRepository) {
        this.fileRepository4Mapper = fileRepository4Mapper;
        this.fileRepository = fileRepository;
    }



    // 上传文件

    @CaptureSql
    public FileEntity uploadFile(MultipartFile file) throws IOException {
        // 创建上传目录（如果不存在）
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 生成保存文件名
        String originalFilename = file.getOriginalFilename();
        String fileExtension = FilenameUtils.getExtension(originalFilename);
        String storedFilename = UUID.randomUUID() + "." + fileExtension;

        // 计算文件MD5
        String md5Hash = DigestUtils.md5Hex(file.getInputStream());

        // 保存文件到磁盘
        Path filePath = uploadPath.resolve(storedFilename);
        Files.copy(file.getInputStream(), filePath);

        // 保存文件信息到数据库
        FileEntity fileEntity = new FileEntity();
        fileEntity.setFileName(originalFilename);
        fileEntity.setFileSize(file.getSize());
        fileEntity.setFilePath(filePath.toString());
        fileEntity.setFileType(file.getContentType());
        fileEntity.setUploadTime(new Date());
        fileEntity.setMd5Hash(md5Hash);
        // 可以设置ownerId等
        fileEntity=fileRepository.save(fileEntity);
        System.out.println("======================================================"+fileEntity.getFileId());
        return fileEntity;
    }
    public FileEntity uploadFile(MultipartFile file,String ownerId) throws IOException {
        // 创建上传目录（如果不存在）
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 生成保存文件名
        String originalFilename = file.getOriginalFilename();
        String fileExtension = FilenameUtils.getExtension(originalFilename);
        String storedFilename = UUID.randomUUID() + "." + fileExtension;

        // 计算文件MD5
        String md5Hash = DigestUtils.md5Hex(file.getInputStream());

        // 保存文件到磁盘
        Path filePath = uploadPath.resolve(storedFilename);
        Files.copy(file.getInputStream(), filePath);

        // 保存文件信息到数据库
        FileEntity fileEntity = new FileEntity();
        fileEntity.setFileName(originalFilename);
        fileEntity.setFileSize(file.getSize());
        fileEntity.setFilePath(filePath.toString());
        fileEntity.setFileType(file.getContentType());
        fileEntity.setUploadTime(new Date());
        fileEntity.setMd5Hash(md5Hash);
        fileEntity.setOwnerId(Integer.valueOf(ownerId));
        // 可以设置ownerId等
        fileEntity=fileRepository.save(fileEntity);
        //mybatismapper
        //fileRepository4Mapper.save1(fileEntity);
        System.out.println("======================================================"+fileEntity.getFileId());
        return fileEntity;
    }


    // 下载文件
    public File downloadFile(Long fileId) {
        FileEntity fileEntity = fileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found"));

        return new File(fileEntity.getFilePath());
    }

    // 获取所有文件列表
    public List<FileEntity> getAllFiles() {
        return fileRepository.findAll();
    }
    //根据条件获取文件列表 owner_id

    /**
     * 根据所有者ID查询文件列表
     * @param ownerId 所有者ID
     * @return 匹配的文件列表
     */
    public List<FileEntity> findFilesByOwnerId(int ownerId) {
        return fileRepository.findByOwnerId(ownerId);
    }
    /**
     * 根据ID删除文件（基础版）
     */
    @Transactional
    public void deleteFileById(Long fileId) {
        fileRepository.deleteById(fileId);
    }

    public List<FileEntity> findByOwnerIdOrOwnerIdIsNull(int ownerId) {
        return fileRepository.findByOwnerIdOrOwnerIdIsNull(ownerId);
    }
    public List<FileEntity> getFilesByOwner(Integer ownerId) {
        // 调用动态查询方法
        return fileRepository.findByOwnerIdOrNull(ownerId);
    }



    public List<FileEntity> findByOwnerIdOrNullWithOrder(Integer ownerId) {
        // 调用动态查询方法
        return fileRepository.findByOwnerIdOrNullWithOrder(ownerId);
    }
    @Transactional
    public void deleteByOwnerId(int ownerId) {
         fileRepository.deleteByOwnerId(ownerId);
    }
}
