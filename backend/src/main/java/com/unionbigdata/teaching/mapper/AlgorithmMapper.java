package com.unionbigdata.teaching.mapper;

import com.unionbigdata.teaching.entity.Algorithm;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AlgorithmMapper {
    List<Algorithm> selectAlgorithmList(Algorithm algorithm);

    Algorithm selectAlgorithmById(Long algorithmId);

    int insertAlgorithm(Algorithm algorithm);

    int updateAlgorithm(Algorithm algorithm);

    int deleteAlgorithmById(Long algorithmId);
}