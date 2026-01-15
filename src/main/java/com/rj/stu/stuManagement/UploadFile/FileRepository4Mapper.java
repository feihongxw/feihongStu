package com.rj.stu.stuManagement.UploadFile;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface  FileRepository4Mapper {
    @Insert("INSERT INTO files(file_name, file_size, file_path, file_type, upload_time) " +
            "VALUES(#{fileName}, #{fileSize}, #{filePath}, #{fileType}, #{uploadTime})")
    @Options(useGeneratedKeys = true, keyProperty = "fileId")
    int save1(FileEntity fileEntity);
}
