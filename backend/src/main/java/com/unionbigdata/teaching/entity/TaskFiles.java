package com.unionbigdata.teaching.entity;


public class TaskFiles {

  private long fileId;
  private String scRnaSeqFile;
  private String scAtacSeqFile;
  private String tagFile;
  private String taskName;


  public long getFileId() {
    return fileId;
  }

  public void setFileId(long fileId) {
    this.fileId = fileId;
  }


  public String getScRnaSeqFile() {
    return scRnaSeqFile;
  }

  public void setScRnaSeqFile(String scRnaSeqFile) {
    this.scRnaSeqFile = scRnaSeqFile;
  }


  public String getScAtacSeqFile() {
    return scAtacSeqFile;
  }

  public void setScAtacSeqFile(String scAtacSeqFile) {
    this.scAtacSeqFile = scAtacSeqFile;
  }


  public String getTagFile() {
    return tagFile;
  }

  public void setTagFile(String tagFile) {
    this.tagFile = tagFile;
  }


  public String getTaskName() {
    return taskName;
  }

  public void setTaskName(String taskName) {
    this.taskName = taskName;
  }

}
