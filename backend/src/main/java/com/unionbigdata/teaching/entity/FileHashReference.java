package com.unionbigdata.teaching.entity;


public class FileHashReference {

  private String hash;
  private String fileName;
  private long referenceCount;


  public String getHash() {
    return hash;
  }

  public void setHash(String hash) {
    this.hash = hash;
  }


  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }


  public long getReferenceCount() {
    return referenceCount;
  }

  public void setReferenceCount(long referenceCount) {
    this.referenceCount = referenceCount;
  }

}
