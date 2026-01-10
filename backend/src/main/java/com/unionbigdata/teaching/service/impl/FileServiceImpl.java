package com.unionbigdata.teaching.service.impl;

import com.unionbigdata.teaching.entity.EncryptionKeys;
import com.unionbigdata.teaching.entity.TaskFiles;
import com.unionbigdata.teaching.mapper.FilesMapper;
import com.unionbigdata.teaching.mapper.TaskMapper;
import com.unionbigdata.teaching.service.IFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;

@Service
public class FileServiceImpl implements IFileService {
    @Autowired
    private FilesMapper filesMapper;

    @Override
    @Transactional
    public void insertFiles(TaskFiles files) {
        filesMapper.insertFiles(files);
    }

    @Override
    @Transactional
    public void updateFiles1(String randomFileName, String taskName) {
        filesMapper.updateFiles1(randomFileName, taskName);
    }

    @Override
    @Transactional
    public void updateFiles2(String randomFileName, String taskName) {
        filesMapper.updateFiles2(randomFileName, taskName);
    }

    @Override
    @Transactional
    public void updateFiles3(String randomFileName, String taskName) {
        filesMapper.updateFiles3(randomFileName, taskName);
    }

    @Override
    @Transactional
    public TaskFiles findFileByTaskName(String taskName) {
        return filesMapper.findFileByTaskName(taskName);
    }

    @Override
    @Transactional
    public String findFileByHash(String hash) {
        return filesMapper.findFileByHash(hash);
    }

    @Override
    @Transactional
    public void updateFileHashNum(String fileName, int index) {
        filesMapper.updateFileHashNum(fileName, index);
    }

    @Override
    public void insertFileHash(String hash, String randomFileName) {
        filesMapper.insertFileHash(hash, randomFileName);
    }

    @Override
    public int getFileHashNum(String fileName) {
        return filesMapper.getFileHashNum(fileName);
    }

    @Override
    public TaskFiles findFilesByTaskName(String taskName) {
        return filesMapper.findFilesByTaskName(taskName);
    }

    @Override
    public EncryptionKeys getEncryptionKeys(int id) {
        return filesMapper.getEncryptionKeys(id);
    }
}
