package com.unionbigdata.teaching.service;

import com.unionbigdata.teaching.entity.Algorithm;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface IAlgorithmService {
    List<Algorithm> selectAlgorithmList(Algorithm algorithm);

    int insertAlgorithm(Algorithm algorithm);

    int updateAlgorithm(Algorithm algorithm);

    int deleteAlgorithmById(Long algorithmId);

    void uploadAndUnzipPackage(MultipartFile file, String algorithmName, String algorithmType) throws Exception;

    String getAlgorithmFigure(Long algorithmId);

    Algorithm selectAlgorithmById(Long algorithmId);
}