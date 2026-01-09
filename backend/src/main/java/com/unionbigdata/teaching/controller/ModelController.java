package com.unionbigdata.teaching.controller;

import com.unionbigdata.teaching.common.Result;
import com.unionbigdata.teaching.entity.Model;
import com.unionbigdata.teaching.service.IModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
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

    @PostMapping("/addChildModel")
    public Result addChildModel(@RequestParam("taskName") String taskName,
                                @RequestParam("modelPath") String modelPath,
                                @RequestParam("pretrainModelPath") String pretrainModelPath,
                                @RequestParam("parameters") String parameters,
                                @RequestParam("extractLabels") String extractLabels,
                                @RequestParam("userId") Long userId,
                                @RequestParam("base_model") long base_model) {
        Model model = modelService.getModelById(base_model);    // 获取基础模型
        model.setModelName(taskName);                           // 更改模型名称为任务名
        model.setModelPath(modelPath);                          // 更新模型地址
        model.setPretrainModelPath(pretrainModelPath);          // 更新预训练模型地址
        model.setParameter(parameters);                         // 更新参数
        model.setExtractLabels(extractLabels);                  // 更新标签映射
        model.setCreatorId(userId);                             // 更新用户名
        model.setBaseModel(base_model);                         // 更新预训练模型

        modelService.addChildModel(model);
        return Result.success();
    }
    @RequestMapping("/findModelsByUserId")
    public Result<List<Model>> findModelsByUserId(@RequestParam("userId") Long userId) {
        try {
            // 调用新的 Service 方法
            List<Model> models = modelService.findModelsWithDetails(userId);
            return Result.success(models);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    @RequestMapping("/updateModelRemark")
    public Result updateModelRemark(@RequestParam("modelId") Long modelId,
                                    @RequestParam("remark") String remark) {
        Model model = new Model();
        model.setModelId(modelId);
        model.setParameter(remark);
        modelService.updateModelRemark(model);
        return Result.success();
    }
}
