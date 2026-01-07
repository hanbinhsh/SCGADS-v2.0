package com.unionbigdata.teaching.controller;

import com.unionbigdata.teaching.sevice.ILogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LogController {
    @Autowired
    private ILogService logServer;

}
