package com.unionbigdata.teaching.service;

import com.unionbigdata.teaching.entity.EncryptionKeys;
import com.unionbigdata.teaching.entity.TaskFiles;

public interface IFileService {
    void insertFiles(TaskFiles files);
    void updateFiles1(String randomFileName, String taskName);
    void updateFiles2(String randomFileName, String taskName);
    void updateFiles3(String randomFileName, String taskName);

    TaskFiles findFileByTaskName(String taskName);

    String findFileByHash(String hash);

    void updateFileHashNum(String fileName, int index);

    void insertFileHash(String hash, String randomFileName);

    int getFileHashNum(String fileName);

    TaskFiles findFilesByTaskName(String taskName);

    EncryptionKeys getEncryptionKeys(int id);
}
