package com.unionbigdata.teaching.service;

import com.unionbigdata.teaching.entity.Task;

import java.util.Map;

public interface ITaskService {
    void insertTask(Task task);
    Map<Object,Object> findTasksByUserId(Long id);
    void deleteTasksByTaskId(Long id);
    Map<Object,Object> findAllTasksWithUserInformation();
    void updateTaskStatus(Long id, Long status,String details);
    Task findTaskByTaskName(String taskName);
    void deleteTasksByTaskName(String taskName);
    void updateTaskStatusByTaskName(String taskName, Long status);
    String findUserNameByTaskName(String taskName);
}
