package com.unionbigdata.teaching.service;

import com.unionbigdata.teaching.entity.Model;

import java.util.List;

public interface IModelService {

    void addModel(Model model);
    List<Model> getAllModels();

    void deleteModel(Long modelId);
    void updateModel(Model model);
}
