package com.unionbigdata.teaching.sevice;

import com.unionbigdata.teaching.vo.UserVO;

import java.util.List;

public interface IUserService {

    /**
     * 根据用户ID查询用户信息
     *
     * @param id
     * @return
     */
    UserVO findById(Long id);

    /**
     * 保存用户
     * @param userVO
     * @return
     */
    Long saveUser(UserVO userVO);

    /**
     * 查询用户列表
     * @return
     */
    List<UserVO> findUserList();
}
