package com.unionbigdata.teaching.controller;

import com.unionbigdata.teaching.common.Result;
import com.unionbigdata.teaching.entity.Model;
import com.unionbigdata.teaching.service.IModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/model")
public class ModelController {

    @Autowired
    private IModelService modelService;

    @RequestMapping("/addModel")
    public Result addModel(@RequestParam("modelName") String modelName,
                           @RequestParam("modelPath") String modelPath,
                           @RequestParam("pretrainModelPath") String pretrainModelPath,
                           @RequestParam("algorithmId") long algorithmId,
                           @RequestParam("extractLabels") String extractLabels,
                           @RequestParam("baseModel") long baseModel,
                           @RequestParam("creatorId") long creatorId
                           ) {
        Model model = new Model();
        model.setModelName(modelName);
        model.setAlgorithmId(algorithmId);
        model.setModelPath(modelPath);
        model.setPretrainModelPath(pretrainModelPath);
        model.setExtractLabels(extractLabels);
        model.setBaseModel(baseModel);
        model.setCreatorId(creatorId);
        modelService.addModel(model);
        return Result.success();
    }

    @RequestMapping("/findAllModels")
    public ResponseEntity<List<Model>> getAllModels() {

        List<Model> models = modelService.getAllModels();
        return ResponseEntity.ok(models);
    }

    @RequestMapping("/deleteModel")
    public Result deleteModel(@RequestParam("modelId") Long modelId) {
        modelService.deleteModel(modelId);
        return Result.success();
    }

    @RequestMapping("/updateModel")
    public Result updateModel(@RequestParam("modelName") String modelName,
                              @RequestParam("modelPath") String modelPath,
                              @RequestParam("pretrainModelPath") String pretrainModelPath,
                              @RequestParam("algorithmId") long algorithmId,
                              @RequestParam("extractLabels") String extractLabels,
                              @RequestParam("creatorId") long creatorId,
                              @RequestParam("parameter") String parameter
    ) {
        Model model = new Model();
        model.setModelName(modelName);
        model.setAlgorithmId(algorithmId);
        model.setModelPath(modelPath);
        model.setPretrainModelPath(pretrainModelPath);
        model.setExtractLabels(extractLabels);
        model.setParameter(parameter);
        model.setCreatorId(creatorId);
        modelService.updateModel(model);
        return Result.success();
    }

}
