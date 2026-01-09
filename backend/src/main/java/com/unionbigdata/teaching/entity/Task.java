package com.unionbigdata.teaching.entity;


public class Task {

  private long taskId;
  private String taskName;
  private java.sql.Timestamp startTime;
  private java.sql.Timestamp endTime;
  private long status;
  private String details;
  private long uploaderId;
  private String type;
  private String parameters;
  private long algorithmId;
  private boolean rePretrain;
  private long modelId;
  private Long pretrainModelId;


  public long getTaskId() {
    return taskId;
  }

  public void setTaskId(long taskId) {
    this.taskId = taskId;
  }


  public String getTaskName() {
    return taskName;
  }

  public void setTaskName(String taskName) {
    this.taskName = taskName;
  }


  public java.sql.Timestamp getStartTime() {
    return startTime;
  }

  public void setStartTime(java.sql.Timestamp startTime) {
    this.startTime = startTime;
  }


  public java.sql.Timestamp getEndTime() {
    return endTime;
  }

  public void setEndTime(java.sql.Timestamp endTime) {
    this.endTime = endTime;
  }


  public long getStatus() {
    return status;
  }

  public void setStatus(long status) {
    this.status = status;
  }


  public String getDetails() {
    return details;
  }

  public void setDetails(String details) {
    this.details = details;
  }


  public long getUploaderId() {
    return uploaderId;
  }

  public void setUploaderId(long uploaderId) {
    this.uploaderId = uploaderId;
  }


  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }


  public String getParameters() {
    return parameters;
  }

  public void setParameters(String parameters) {
    this.parameters = parameters;
  }


  public long getAlgorithmId() {
    return algorithmId;
  }

  public void setAlgorithmId(long algorithmId) {
    this.algorithmId = algorithmId;
  }


  public boolean getRePretrain() {
    return rePretrain;
  }
  public boolean isRePretrain() {
    return rePretrain;
  }

  public void setRePretrain(boolean rePretrain) {
    this.rePretrain = rePretrain;
  }


  public long getModelId() {
    return modelId;
  }

  public void setModelId(long modelId) {this.modelId = modelId;}


  public Long getPretrainModelId() {return pretrainModelId;}

  public void setPretrainModelId(long pretrainModelId) {this.pretrainModelId = pretrainModelId;}
}
