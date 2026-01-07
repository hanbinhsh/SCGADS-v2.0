package com.unionbigdata.teaching.sevice;

import com.unionbigdata.teaching.entity.SysUser;
import com.unionbigdata.teaching.vo.UserVO;

import java.util.List;
import java.util.Map;

public interface IUserService {
    List<SysUser> findUsers();
    SysUser findUserByUserName(String userName);
    void deleteUserByUserID(long userID);
    void register(SysUser user);
    SysUser findUserByUserNameAndPassword(String userName, String password);
    SysUser findUserByEmail(String email);
    SysUser findUserByPhone(String phone);
    void updateUser(SysUser user);
    SysUser findUserByUserId(long userId);
    void approveUser(long userId);
    SysUser findUserByName(String userName);
    Map<Long, String> selectAllUserIdName();
    Long getCompanyIdByUserId(Long userId);
    String findUserCompanyName(String userName);
}
