package com.unionbigdata.teaching.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbigdata.teaching.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {

    List<UserEntity> findUserList();
}
