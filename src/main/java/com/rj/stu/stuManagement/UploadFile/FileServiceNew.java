package com.rj.stu.stuManagement.UploadFile;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class FileServiceNew {

    @Autowired
    private FileRepository fileRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public FileEntity uploadFile(MultipartFile file, long startByte) throws IOException {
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

        // 检查是否已有部分文件
        Optional<FileEntity> existingFileEntity = fileRepository.findByFileNameAndMd5Hash(originalFilename, md5Hash);
        if (existingFileEntity.isPresent()) {
            FileEntity fileEntity = existingFileEntity.get();
            try (RandomAccessFile raf = new RandomAccessFile(filePath.toFile(), "rw")) {
                raf.seek(startByte);
                file.transferTo((Path) raf);
                fileEntity.setFileSize(file.getSize());
                fileEntity.setUploadTime(new Date());
                fileRepository.save(fileEntity);
                return fileEntity;
            }
        } else {
            Files.copy(file.getInputStream(), filePath);
            FileEntity fileEntity = new FileEntity();
            fileEntity.setFileName(originalFilename);
            fileEntity.setFileSize(file.getSize());
            fileEntity.setFilePath(filePath.toString());
            fileEntity.setFileType(file.getContentType());
            fileEntity.setUploadTime(new Date());
            fileEntity.setMd5Hash(md5Hash);
            fileRepository.save(fileEntity);
            return fileEntity;
        }
    }

    public Optional<Long> getUploadedBytes(String fileName, String md5Hash) {
        Optional<FileEntity> fileEntity = fileRepository.findByFileNameAndMd5Hash(fileName, md5Hash);
        if (fileEntity.isPresent()) {
            return Optional.of(fileEntity.get().getFileSize());
        }
        return Optional.empty();
    }
}