package com.unionbigdata.teaching.service.impl;

import com.unionbigdata.teaching.entity.Model;
import com.unionbigdata.teaching.mapper.ModelMapper;
import com.unionbigdata.teaching.service.IModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModelServiceImpl implements IModelService {

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void addModel(Model model) {
        System.out.println(model.getModelId());
        modelMapper.addModel(model);
    }

    @Override
    public List<Model> getAllModels() {
        return modelMapper.getAllModels();
    }

    @Override
    public void deleteModel(Long modelId) {
        modelMapper.deleteModel(modelId);
    }

    @Override
    public void updateModel(Model model) {
        modelMapper.updateModel(model);
    }
}
