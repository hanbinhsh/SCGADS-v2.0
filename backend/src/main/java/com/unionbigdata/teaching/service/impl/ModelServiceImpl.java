package com.unionbigdata.teaching.service.impl;

import com.unionbigdata.teaching.entity.Model;
import com.unionbigdata.teaching.mapper.ModelMapper;
import com.unionbigdata.teaching.service.IModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ModelServiceImpl implements IModelService {


    private ModelMapper modelMapper;

    @Override
    public void addModel(Model model) {
        System.out.println(model.getModelId());
        modelMapper.addModel(model);
    }
}
