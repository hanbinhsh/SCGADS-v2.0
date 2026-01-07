package com.unionbigdata.teaching.controller;

import com.unionbigdata.teaching.common.Result;
import com.unionbigdata.teaching.entity.Model;
import com.unionbigdata.teaching.service.IModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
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
}
