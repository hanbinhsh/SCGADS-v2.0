package com.unionbigdata.teaching.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

public class Model {

  private long modelId;
  private long algorithmId;
  private String modelName;
  private String modelPath;
  private String extractLabels;
  private String pretrainModelPath;
  private long baseModel;
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
  private java.sql.Timestamp createdTime;
  private long creatorId;
  private String parameter;

  // ================== 【新增】扩展字段 (用于前端展示) ==================
  private String algorithmName; // 算法名称
  private String algorithmType; // 算法类型
  private String userName;      // 创建者用户名
  private String companyName;   // 公司名

  public long getModelId() {
    return modelId;
  }

  public void setModelId(long modelId) {
    this.modelId = modelId;
  }


  public long getAlgorithmId() {
    return algorithmId;
  }

  public void setAlgorithmId(long algorithmId) {
    this.algorithmId = algorithmId;
  }


  public String getModelName() {
    return modelName;
  }

  public void setModelName(String modelName) {
    this.modelName = modelName;
  }


  public String getModelPath() {
    return modelPath;
  }

  public void setModelPath(String modelPath) {
    this.modelPath = modelPath;
  }


  public String getExtractLabels() {
    return extractLabels;
  }

  public void setExtractLabels(String extractLabels) {
    this.extractLabels = extractLabels;
  }


  public String getPretrainModelPath() {
    return pretrainModelPath;
  }

  public void setPretrainModelPath(String pretrainModelPath) {
    this.pretrainModelPath = pretrainModelPath;
  }


  public long getBaseModel() {
    return baseModel;
  }

  public void setBaseModel(long baseModel) {
    this.baseModel = baseModel;
  }


  public java.sql.Timestamp getCreatedTime() {
    return createdTime;
  }

  public void setCreatedTime(java.sql.Timestamp createdTime) {
    this.createdTime = createdTime;
  }


  public long getCreatorId() {
    return creatorId;
  }

  public void setCreatorId(long creatorId) {
    this.creatorId = creatorId;
  }


  public String getParameter() { return parameter; }

  public void setParameter(String parameter) { this.parameter = parameter; }

  public String getAlgorithmName() { return algorithmName; }
  public void setAlgorithmName(String algorithmName) { this.algorithmName = algorithmName; }

  public String getAlgorithmType() { return algorithmType; }
  public void setAlgorithmType(String algorithmType) { this.algorithmType = algorithmType; }

  public String getUserName() { return userName; }
  public void setUserName(String userName) { this.userName = userName; }

  public String getCompanyName() { return companyName; }
  public void setCompanyName(String companyName) { this.companyName = companyName; }

}
