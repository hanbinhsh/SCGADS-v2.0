package com.unionbigdata.teaching.mapper;

import com.unionbigdata.teaching.entity.Model;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ModelMapper {
    void addModel(Model model);
    List<Model> getAllModels();
    void deleteModel(Long modelId);
    void updateModel(Model model);
    Model getModelById(Long modelId);
    List<Model> findModelsByUserID(long userID);
    String getBaseModelName(Long baseModel);
    void addChildModel(Model model);
}
