package com.unionbigdata.teaching.service;

import com.unionbigdata.teaching.entity.Model;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IModelService {

    void addModel(Model model);
    List<Model> getAllModels();

    void deleteModel(Long modelId);
    void updateModel(Model model);

    Model getModelById(Long modelId);
    List<Model> findModelsByUserID(long userId);
    String getBaseModelName(Long baseModel);
    void uploadAndUnzipPackage(MultipartFile file, String modelName, String modelType) throws Exception;
    void addChildModel(Model model);
}
