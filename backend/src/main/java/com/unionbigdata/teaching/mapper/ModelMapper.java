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

    // 1. 获取带详情的模型列表 (用于WorkSpace)
    List<Model> selectModelsWithDetails(@Param("userId") Long userId);

    // 2. 单独更新备注
    void updateModelRemark(Model model);

    void addChildModel(Model model);
}
