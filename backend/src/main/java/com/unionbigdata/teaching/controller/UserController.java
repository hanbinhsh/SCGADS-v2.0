package com.unionbigdata.teaching.controller;

import com.unionbigdata.teaching.common.Result;
import com.unionbigdata.teaching.entity.SysUser;
import com.unionbigdata.teaching.service.ILogService;
import com.unionbigdata.teaching.service.ITaskService;
import com.unionbigdata.teaching.service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户管理控制器
 * 负责处理用户相关的 HTTP 请求
 * 
 * 功能包括：
 * 1. 用户查询（查询所有用户、根据ID查询、根据用户名查询）
 * 2. 用户注册和登录
 * 3. 用户信息更新
 * 4. 用户删除（单个和批量）
 * 5. 用户审核（通过/拒绝注册申请）
 * 6. 用户搜索
 * 
 * @author AI Assistant
 */
@RestController
// ↑ @RestController：Spring Web 注解
// 作用：标记这是 REST 控制器，方法的返回值会自动转换为 JSON
// 等同于 @Controller + @ResponseBody
// 注意：类上没有 @RequestMapping，所以每个方法的路径都是绝对路径
public class UserController {

    @Autowired
    // ↑ @Autowired：自动注入注解
    // 作用：Spring 会自动找到 IUserService 类型的对象并注入
    private IUserService userServer;
    // ↑ userServer：用户服务对象
    // 注意：命名应该是 userService，但现有代码使用 userServer，保持一致性

    @Resource
    // ↑ @Resource：资源注入注解（也可以使用 @Autowired）
    // 作用：注入日志服务对象
    private ILogService logServer;
    // ↑ logServer：日志服务对象，用于记录用户操作日志

    @Resource
    private ITaskService taskServer;
    // ↑ taskServer：任务服务对象（当前未使用，保留用于扩展）
    
    /**
     * 查询所有用户
     * 
     * @return 返回所有用户的列表
     * 
     * API 路径: GET /api/users/findUsers
     * 用途: 管理员查看系统中的所有用户
     */
    @GetMapping("/findUsers")
    // ↑ @GetMapping：GET 请求映射注解
    // 作用：明确指定这个接口只接受 GET 请求
    // 完整路径：http://localhost:8828/findUsers
    @CrossOrigin(origins = "*")
    // ↑ @CrossOrigin：跨域注解
    // 作用：允许前端从不同域名访问这个接口
    // origins = "*"：允许所有域名访问（生产环境建议指定具体域名）
    public Result<List<SysUser>> findUsers() {
        // ↑ public：公共方法，可以被外部调用
        // Result<List<SysUser>>：返回类型
        //   - Result：统一返回结果类，包含 code、msg、data
        //   - List<SysUser>：用户列表
        // findUsers()：方法名，查询所有用户
        
        // 第一步：调用 Service 层获取所有用户
        List<SysUser> users = userServer.findUsers();
        // ↑ List<SysUser>：用户列表类型
        // users：变量名，存储查询到的所有用户
        // userServer.findUsers()：调用 Service 层的方法

        // 第二步：处理头像数据（将二进制数据转换为 Base64 字符串）
        // 因为数据库中头像存储为 BLOB（二进制），需要转换为字符串供前端使用
        for (SysUser user : users) {
            // ↑ for-each 循环：遍历用户列表
            // 语法：for (元素类型 变量名 : 集合) { ... }
            // 每次循环，user 变量指向列表中的一个用户对象
            
            if (user.getAvatar() != null) {
                // ↑ if：条件判断
                // user.getAvatar()：获取用户的头像（字节数组）
                // != null：不等于 null，判断头像是否存在
                
                String base64Avatar = Base64.getEncoder().encodeToString(user.getAvatar());
                // ↑ Base64 编码：将二进制数据转换为字符串
                // Base64.getEncoder()：获取 Base64 编码器
                // encodeToString()：将字节数组编码为字符串
                // 前端可以直接使用：<img src="data:image/jpeg;base64,{base64Avatar}" />
                
                user.setAvatarBase64(base64Avatar);
                // ↑ 将 Base64 编码的头像保存到 avatarBase64 属性中
                
                user.setAvatar(null);
                // ↑ 清除二进制数据，减少 JSON 传输的数据量
                // 因为我们已经有了 Base64 字符串，不需要再传输二进制数据
            }
        }
        
        // 第三步：返回结果
        return Result.success(users);
        // ↑ Result.success()：创建成功的结果对象
        // 返回的 JSON 格式：
        // {
        //   "code": 200,
        //   "msg": null,
        //   "data": [用户列表]
        // }
    }

    @RequestMapping("/login")
    public Result<SysUser> login(@RequestBody Map<String, String> map) {
        SysUser user = userServer.findUserByUserNameAndPassword(map.get("userName"), map.get("password"));
        if(user != null ) {
            if(user.getIsVerified()==0){
                return Result.error("Your registration has not been approved by an administrator!");
            }
            if (user.getAvatar() != null) {
                String base64Avatar = Base64.getEncoder().encodeToString(user.getAvatar());
                user.setAvatarBase64(base64Avatar); // 添加 Base64 编码字段
                user.setAvatar(null);
            }
            return Result.success(user);
        }
        else
            return Result.error("the username or password is wrong!");
    }

    @RequestMapping("/deleteUserByUserID")
    @CrossOrigin(origins = "*")
    public void deleteUserByUserID(@RequestParam long userID){
        userServer.deleteUserByUserID(userID);
    }

    @RequestMapping("/updateUser")
    @CrossOrigin(origins = "*")
    public ResponseEntity<String> updateUser(@RequestParam("userId") Long userId,
                                             @RequestParam("userName") String userName,
                                             @RequestParam("email") String email,
                                             @RequestParam("phone") String phone,
                                             @RequestParam("isAdmin") Long isAdmin,
                                             @RequestParam(value = "psw", required = false) String psw,
                                             @RequestParam(value = "avatar", required = false) MultipartFile avatar) {

        try {
            // 处理用户信息
            SysUser user = new SysUser();
            user.setUserId(userId);
            user.setUserName(userName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setIsAdmin(isAdmin);
            user.setPsw(psw);

            // 如果有上传的头像文件，处理头像文件
            if (avatar != null && !avatar.isEmpty()) {
                byte[] avatarBytes = avatar.getBytes();
                user.setAvatar(avatarBytes); // 头像字段存储为 BLOB
            }

            userServer.updateUser(user);

            return ResponseEntity.ok("User updated successfully.");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update user.");
        }
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody SysUser SysUser) {
        if(userServer.findUserByUserName(SysUser.getUserName())!=null) {
            return Result.error("The username already exists!");
        }
        else if(userServer.findUserByEmail(SysUser.getEmail())!=null) {
            return Result.error("The email address is registered!");
        }
        else if(userServer.findUserByPhone(SysUser.getPhone())!=null) {
            return Result.error("The phone number is registered!");
        }else{
            userServer.register(SysUser);
            SysUser user = userServer.findUserByUserName(SysUser.getUserName());
            this.logServer.insertLog(user.getUserId(),"注册账号",3);
            return Result.success();
        }
    }

    @RequestMapping("/findUserByUserId")
    public ResponseEntity<SysUser> findUserByUserId(@RequestBody Map<String, String> map) {
        Long userId = Long.parseLong(map.get("userId"));
        SysUser user = userServer.findUserByUserId(userId);
        // 将头像从 BLOB 转换为 Base64 编码
        if (user.getAvatar() != null) {
            String base64Avatar = Base64.getEncoder().encodeToString(user.getAvatar());
            user.setAvatarBase64(base64Avatar); // 添加 Base64 编码字段
            user.setAvatar(null);
        }
        return ResponseEntity.ok(user);
    }

    @RequestMapping("/approveUser")
    @CrossOrigin(origins = "*")
    public Result<String> approveUser(@RequestParam("userId") Long userId) {
        userServer.approveUser(userId);
        return Result.success();
    }

    @RequestMapping("/queryIfExistsUserByUserName")
    public Map<String,Object> queryIfExistsUserByUserName(@RequestParam String userName) {  //FINISHED
        Map<String, Object> data = new HashMap<>();
        SysUser user = userServer.findUserByName(userName);
        if(user!=null){
            data.put("state",1);
            data.put("userId",user.getUserId());
        }else{
            data.put("state",0);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200 );
        result.put("msg", "请求执行成功并返回相应数据");
        result.put("data",data);
        return result;
    }

    @GetMapping("/selectAllUserIdName")
    public Result<Map<Long,String>> selectAllUserIdName() {
        Map<Long, String> userList = userServer.selectAllUserIdName();
        return Result.success(userList);
    }

    @PostMapping("/findUserCompanyName")
    public Result<String> findUserCompanyName(@RequestParam String userName){
        return Result.success(userServer.findUserCompanyName(userName));
    }

    /**
     * 搜索用户（根据关键词模糊搜索用户名、邮箱、电话）
     * 
     * @param keyword 搜索关键词
     * @return 匹配的用户列表
     * 
     * API 路径: GET /searchUsers
     * 用途: 根据关键词搜索用户，支持模糊匹配
     */
    @GetMapping("/searchUsers")
    // ↑ @GetMapping：GET 请求映射
    @CrossOrigin(origins = "*")
    public Result<List<SysUser>> searchUsers(@RequestParam("keyword") String keyword) {
        // ↑ @RequestParam("keyword")：从请求参数中获取 keyword
        // keyword：搜索关键词，可以是用户名、邮箱、电话的一部分
        
        // 第一步：获取所有用户
        List<SysUser> allUsers = userServer.findUsers();
        // ↑ 先获取所有用户，然后在内存中过滤
        // 注意：如果用户数量很大，应该在数据库层面进行模糊查询（使用 SQL LIKE）
        
        // 第二步：过滤匹配的用户（模糊搜索）
        List<SysUser> matchedUsers = new java.util.ArrayList<>();
        // ↑ 创建新列表，存储匹配的用户
        
        keyword = keyword.toLowerCase().trim();
        // ↑ toLowerCase()：转换为小写，实现不区分大小写的搜索
        // trim()：去除首尾空格
        
        for (SysUser user : allUsers) {
            // ↑ 遍历所有用户
            boolean isMatch = false;
            // ↑ 标记是否匹配
            
            // 检查用户名是否包含关键词
            if (user.getUserName() != null && 
                user.getUserName().toLowerCase().contains(keyword)) {
                isMatch = true;
            }
            // ↑ contains()：字符串包含方法，检查是否包含关键词
            
            // 检查邮箱是否包含关键词
            if (!isMatch && user.getEmail() != null && 
                user.getEmail().toLowerCase().contains(keyword)) {
                isMatch = true;
            }
            
            // 检查电话是否包含关键词
            if (!isMatch && user.getPhone() != null && 
                user.getPhone().contains(keyword)) {
                isMatch = true;
            }
            
            // 如果匹配，添加到结果列表
            if (isMatch) {
                matchedUsers.add(user);
                // ↑ add()：向列表中添加元素
            }
        }
        
        // 第三步：处理头像（转换为 Base64）
        for (SysUser user : matchedUsers) {
            if (user.getAvatar() != null) {
                String base64Avatar = Base64.getEncoder().encodeToString(user.getAvatar());
                user.setAvatarBase64(base64Avatar);
                user.setAvatar(null);
            }
        }
        
        // 第四步：返回结果
        return Result.success(matchedUsers);
    }

    /**
     * 获取用户统计信息
     * 
     * @return 用户统计数据（总数、管理员数、已审核数等）
     * 
     * API 路径: GET /getUserStatistics
     * 用途: 获取用户相关的统计数据，用于仪表板显示
     */
    @GetMapping("/getUserStatistics")
    @CrossOrigin(origins = "*")
    public Result<Map<String, Object>> getUserStatistics() {
        // ↑ Map<String, Object>：键值对集合，用于存储统计数据
        
        // 第一步：获取所有用户
        List<SysUser> allUsers = userServer.findUsers();
        
        // 第二步：统计各类用户数量
        int totalUsers = allUsers.size();
        // ↑ size()：获取列表长度
        
        int adminCount = 0;
        // ↑ 管理员数量
        
        int verifiedCount = 0;
        // ↑ 已审核用户数量
        
        int unverifiedCount = 0;
        // ↑ 未审核用户数量
        
        for (SysUser user : allUsers) {
            // 统计管理员数量
            if (user.getIsAdmin() == 1) {
                adminCount++;
                // ↑ ++：自增运算符，等同于 adminCount = adminCount + 1
            }
            
            // 统计已审核和未审核用户数量
            if (user.getIsVerified() == 1) {
                verifiedCount++;
            } else {
                unverifiedCount++;
            }
        }
        
        // 第三步：封装统计数据
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalUsers", totalUsers);
        statistics.put("adminCount", adminCount);
        statistics.put("verifiedCount", verifiedCount);
        statistics.put("unverifiedCount", unverifiedCount);
        statistics.put("regularUserCount", totalUsers - adminCount);
        // ↑ 普通用户数量 = 总用户数 - 管理员数
        
        // 第四步：返回结果
        return Result.success(statistics);
        // 返回的 JSON 格式：
        // {
        //   "code": 200,
        //   "data": {
        //     "totalUsers": 100,
        //     "adminCount": 5,
        //     "verifiedCount": 90,
        //     "unverifiedCount": 10,
        //     "regularUserCount": 95
        //   }
        // }
    }

    /**
     * 批量审核用户（批量通过用户注册申请）
     * 
     * @param userIds 用户ID列表
     * @return 操作结果
     * 
     * API 路径: POST /batchApproveUsers
     * 用途: 管理员批量审核多个用户的注册申请
     */
    @PostMapping("/batchApproveUsers")
    @CrossOrigin(origins = "*")
    public Result<String> batchApproveUsers(@RequestBody List<Long> userIds) {
        // ↑ @RequestBody：从请求体中获取 JSON 数据
        // List<Long>：用户ID列表，例如：[1, 2, 3]
        
        // 第一步：验证参数
        if (userIds == null || userIds.isEmpty()) {
            return Result.error("用户ID列表不能为空");
        }
        
        // 第二步：批量审核用户
        int successCount = 0;
        // ↑ 成功审核的数量
        
        for (Long userId : userIds) {
            // ↑ 遍历用户ID列表
            try {
                // ↑ try：异常处理，如果某个用户审核失败，继续处理下一个
                userServer.approveUser(userId);
                successCount++;
            } catch (Exception e) {
                // ↑ catch：捕获异常
                // 记录错误日志（这里简化处理，实际应该记录详细日志）
                System.err.println("审核用户失败，用户ID: " + userId + ", 错误: " + e.getMessage());
            }
        }
        
        // 第三步：返回结果
        String message = String.format("成功审核 %d/%d 个用户", successCount, userIds.size());
        // ↑ String.format()：格式化字符串
        // %d：整数占位符
        return Result.success(message);
    }

//    @Operation(summary = "根据Id查询用户信息")
//    @GetMapping("/{id}")
//    public Result<UserVO> findById(@PathVariable Long id) {
//        return Result.ok(testService.findById(id));
//    }
//
//    @Operation(summary = "新增用户")
//    @PostMapping
//    public Result<Long> saveUser(@RequestBody UserVO userVO) {
//        return Result.ok(testService.saveUser(userVO));
//    }
//
//    @Operation(summary = "查询用户列表")
//    @GetMapping("/list")
//    public Result<List<UserVO>> findUserList() {
//        return Result.ok(testService.findUserList());
//    }
}
