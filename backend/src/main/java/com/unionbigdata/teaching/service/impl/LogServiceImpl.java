package com.unionbigdata.teaching.service.impl;

import com.unionbigdata.teaching.mapper.LogMapper;
import com.unionbigdata.teaching.service.ILogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class LogServiceImpl implements ILogService {
    @Autowired
    private LogMapper logMapper;

    @Override
    public Map<Object, Object> findAllLogs() {
        return logMapper.findAllLogs();
    }

    @Override
    public void insertLog(long userId,String act ,long importance){
        logMapper.insertLog(userId, act,importance);
    }
}
