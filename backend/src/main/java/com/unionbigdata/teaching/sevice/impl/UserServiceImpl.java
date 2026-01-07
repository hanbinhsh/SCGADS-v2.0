package com.unionbigdata.teaching.sevice.impl;

import com.unionbigdata.teaching.entity.SysUser;
import com.unionbigdata.teaching.mapper.UserMapper;
import com.unionbigdata.teaching.sevice.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public List<SysUser> findUsers() {
        return userMapper.findUsers();
    }

    @Override
    @Transactional
    public SysUser findUserByUserName(String userName) {
        return userMapper.findUserByUserName(userName);
    }

    @Override
    public void deleteUserByUserID(long userID) {
        userMapper.deleteUserByUserID(userID);
    }

    @Override
    @Transactional
    public SysUser findUserByUserNameAndPassword(String userName, String password) {
        return userMapper.findUserByUserNameAndPassword(userName, password);
    }

    @Override
    public void register(SysUser scmoannouser) {userMapper.register(scmoannouser);}

    @Override
    public SysUser findUserByEmail(String email) {
        return userMapper.findUserByUserEmail(email);
    }

    @Override
    public SysUser findUserByPhone(String phone) {
        return userMapper.findUserByUserPhone(phone);
    }

    @Override
    public void updateUser(SysUser scmoannouser) {
        userMapper.updateUser(scmoannouser);
    }

    @Override
    public SysUser findUserByUserId(long userId){return userMapper.findUserByUserId(userId);}

    @Override
    public void approveUser(long userId){userMapper.approveUser(userId);}

    @Transactional(readOnly = true)
    @Override
    public SysUser findUserByName(String userName){
        return userMapper.findUserByName(userName);
    }

    @Override
    public Map<Long, String> selectAllUserIdName() {
        return userMapper.selectAllUserIdName();
    }

    @Override
    public Long getCompanyIdByUserId(Long userId) {return userMapper.getCompanyIdByUserId(userId);}

    @Override
    public String findUserCompanyName(String userName) {return userMapper.findUserCompanyName(userName);}
}
