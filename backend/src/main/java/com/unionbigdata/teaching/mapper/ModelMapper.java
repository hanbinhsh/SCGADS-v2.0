package com.unionbigdata.teaching.mapper;

import com.unionbigdata.teaching.entity.Model;

import java.util.List;

public interface ModelMapper {
    void addModel(Model model);
    List<Model> getAllModels();
    void deleteModel(Long modelId);
    void updateModel(Model model);
}
