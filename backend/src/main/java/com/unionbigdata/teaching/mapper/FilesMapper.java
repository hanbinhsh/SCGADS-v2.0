package com.unionbigdata.teaching.mapper;

import com.unionbigdata.teaching.entity.EncryptionKeys;
import com.unionbigdata.teaching.entity.TaskFiles;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FilesMapper {
    public void insertFiles(TaskFiles files);
    public void updateFiles1(@Param("randomFileName") String randomFileName, @Param("taskName") String taskName);
    public void updateFiles2(@Param("randomFileName") String randomFileName, @Param("taskName") String taskName);
    public void updateFiles3(@Param("randomFileName") String randomFileName, @Param("taskName") String taskName);

    TaskFiles findFileByTaskName(String taskName);
    String findFileByHash(@Param("hash") String hash);
    void updateFileHashNum(@Param("fileName") String fileName, @Param("index") int index);
    void insertFileHash(@Param("hash") String hash, @Param("randomFileName") String randomFileName);
    int getFileHashNum(@Param("fileName") String fileName);
    EncryptionKeys getEncryptionKeys(@Param("id") int id);
    TaskFiles findFilesByTaskName(@Param("taskName") String taskName);
}
