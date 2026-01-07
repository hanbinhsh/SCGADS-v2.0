package com.unionbigdata.teaching.entity;


import com.fasterxml.jackson.annotation.JsonFormat;

public class Algorithm {

  private long algorithmId;
  private String algorithmName;
  private String algorithmType;
  private String predictFilePath;
  private String trainFilePath;
  private String figurePath;
  private String defaultParameters;
  private String remark;
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
  private java.sql.Timestamp createdTime;
  private String userName;
  private String companyName;
  private long pretrainModel;


  public long getAlgorithmId() {
    return algorithmId;
  }

  public void setAlgorithmId(long algorithmId) {
    this.algorithmId = algorithmId;
  }


  public String getAlgorithmName() {
    return algorithmName;
  }

  public void setAlgorithmName(String algorithmName) {
    this.algorithmName = algorithmName;
  }


  public String getAlgorithmType() {
    return algorithmType;
  }

  public void setAlgorithmType(String algorithmType) {
    this.algorithmType = algorithmType;
  }


  public String getPredictFilePath() {
    return predictFilePath;
  }

  public void setPredictFilePath(String predictFilePath) {
    this.predictFilePath = predictFilePath;
  }


  public String getTrainFilePath() {
    return trainFilePath;
  }

  public void setTrainFilePath(String trainFilePath) {
    this.trainFilePath = trainFilePath;
  }


  public String getFigurePath() {
    return figurePath;
  }

  public void setFigurePath(String figurePath) {
    this.figurePath = figurePath;
  }


  public String getDefaultParameters() {
    return defaultParameters;
  }

  public void setDefaultParameters(String defaultParameters) {
    this.defaultParameters = defaultParameters;
  }


  public String getRemark() {
    return remark;
  }

  public void setRemark(String remark) {
    this.remark = remark;
  }


  public java.sql.Timestamp getCreatedTime() {
    return createdTime;
  }

  public void setCreatedTime(java.sql.Timestamp createdTime) {
    this.createdTime = createdTime;
  }


  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }


  public String getCompanyName() {
    return companyName;
  }

  public void setCompanyName(String companyName) {
    this.companyName = companyName;
  }


  public long getPretrainModel() {
    return pretrainModel;
  }

  public void setPretrainModel(long pretrainModel) {
    this.pretrainModel = pretrainModel;
  }

}
