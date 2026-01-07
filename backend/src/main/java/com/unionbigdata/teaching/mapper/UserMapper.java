package com.unionbigdata.teaching.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbigdata.teaching.entity.SysUser;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper{

    List<SysUser> findUsers();
    SysUser findUserByUserName(String userName);
    void register(SysUser user);
    SysUser findUserByUserNameAndPassword(@Param("userName") String userName, @Param("password") String password);
    SysUser findUserByUserEmail(String email);
    SysUser findUserByUserPhone(String phone);
    void deleteUserByUserID(long userID);
    void updateUser(SysUser user);
    SysUser findUserByUserId(long userId);
    void approveUser(long userId);
    SysUser findUserByName(@Param("userName") String userName);
    @MapKey("user_id")
    Map<Long, String> selectAllUserIdName();
    Long getCompanyIdByUserId(Long userId);
    String findUserCompanyName(String userName);
}
