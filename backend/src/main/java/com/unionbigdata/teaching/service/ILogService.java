package com.unionbigdata.teaching.service;

import java.util.Map;

public interface ILogService {
    Map<Object, Object> findAllLogs();
    void insertLog(long userId, String act,long importance);
}
