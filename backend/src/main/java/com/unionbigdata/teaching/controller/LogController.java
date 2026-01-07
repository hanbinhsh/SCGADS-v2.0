package com.unionbigdata.teaching.controller;

import com.unionbigdata.teaching.common.Result;
import com.unionbigdata.teaching.service.ILogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;
import java.util.Map;

@RestController
public class LogController {
    @Autowired
    private ILogService logServer;

    @GetMapping("/findAllLogs")
    // ↑ @GetMapping：GET 请求映射注解
    // 作用：明确指定这个接口只接受 GET 请求
    // 比 @RequestMapping 更具体，更符合 RESTful 规范
    @CrossOrigin(origins = "*")
    // ↑ @CrossOrigin：跨域注解
    // 作用：允许前端从不同域名访问这个接口
    public Result<Map<Object,Object>> findAllLogs(){
        // ↑ 查询所有日志的方法
        // 返回类型：Result<Map<Object, Object>>
        //   - Result：统一返回结果类，包含 code、msg、data
        //   - Map<Object, Object>：日志和用户信息的映射
        
        // 调用 Service 层获取所有日志（包含用户信息）
        Map<Object, Object> LogsWithUserInfo = logServer.findAllLogs();
        // ↑ LogsWithUserInfo：变量名，存储查询结果
        // 数据结构：{logId: {日志信息+用户信息}, ...}

        // 如果查询结果为空，直接返回
        if (LogsWithUserInfo == null || LogsWithUserInfo.isEmpty()) {
            return Result.success(LogsWithUserInfo);
        }

        // 遍历所有日志信息和用户信息，并转换用户头像
        // 因为数据库中头像存储为二进制（BLOB），需要转换为 Base64 字符串供前端使用
        for (Object log : LogsWithUserInfo.keySet()) {
            // ↑ for-each 循环：遍历 Map 的所有 key（log_id）
            // keySet()：返回 Map 中所有 key 的集合
            
            Object logInfo = LogsWithUserInfo.get(log);
            // ↑ get(key)：从 Map 中获取指定 key 的值
            // logInfo：一条日志和用户信息的组合
            
            if (logInfo instanceof Map) {
                // ↑ instanceof：类型检查，判断 logInfo 是否是 Map 类型
                Map<String, Object> userMap = (Map<String, Object>) logInfo;
                // ↑ 强制类型转换：将 Object 转换为 Map<String, Object>
                
                if (userMap.get("avatar") instanceof byte[] avatarBytes) {
                    // ↑ Java 14+ 模式匹配：同时进行类型检查和变量赋值
                    // 如果 avatar 是 byte[] 类型，则将值赋给 avatarBytes
                    
                    String base64Avatar = Base64.getEncoder().encodeToString(avatarBytes);
                    // ↑ Base64 编码：将二进制数据转换为字符串
                    // getEncoder()：获取 Base64 编码器
                    // encodeToString()：编码为字符串
                    // 前端可以直接使用这个字符串显示图片：<img src="data:image/jpeg;base64,{base64Avatar}" />
                    
                    userMap.put("avatarBase64", base64Avatar);
                    // ↑ 将 Base64 编码的头像添加到 Map 中
                    // "avatarBase64"：新的 key
                    // base64Avatar：编码后的字符串
                }
            }
        }

        return Result.success(LogsWithUserInfo);
        // ↑ 返回成功结果，包含处理后的日志数据
        // Result.success()：创建成功的结果对象
        // 返回的 JSON 格式：
        // {
        //   "code": 200,
        //   "msg": null,
        //   "data": {日志和用户信息}
        // }
    }

    @RequestMapping("/insertLog")
    public void insertDeleteFileLog(@RequestBody Map<String, String> map) {
        this.logServer.insertLog(Long.parseLong(map.get("userId")),map.get("act"),Long.parseLong(map.get("importance")));
    }
}
