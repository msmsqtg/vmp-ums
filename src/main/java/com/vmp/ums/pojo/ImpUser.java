package com.vmp.ums.pojo;


public class ImpUser {

  private long id;
  private String openid;
  private long sourceType;
  private String sourceOpenid;
  private String nickname;
  private String phone;
  private String profilePhoto;
  private long status;
  private java.sql.Timestamp createTime;
  private java.sql.Timestamp updateTime;
  private java.sql.Timestamp deleteTime;


  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }


  public String getOpenid() {
    return openid;
  }

  public void setOpenid(String openid) {
    this.openid = openid;
  }


  public long getSourceType() {
    return sourceType;
  }

  public void setSourceType(long sourceType) {
    this.sourceType = sourceType;
  }


  public String getSourceOpenid() {
    return sourceOpenid;
  }

  public void setSourceOpenid(String sourceOpenid) {
    this.sourceOpenid = sourceOpenid;
  }


  public String getNickname() {
    return nickname;
  }

  public void setNickname(String nickname) {
    this.nickname = nickname;
  }


  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }


  public String getProfilePhoto() {
    return profilePhoto;
  }

  public void setProfilePhoto(String profilePhoto) {
    this.profilePhoto = profilePhoto;
  }


  public long getStatus() {
    return status;
  }

  public void setStatus(long status) {
    this.status = status;
  }


  public java.sql.Timestamp getCreateTime() {
    return createTime;
  }

  public void setCreateTime(java.sql.Timestamp createTime) {
    this.createTime = createTime;
  }


  public java.sql.Timestamp getUpdateTime() {
    return updateTime;
  }

  public void setUpdateTime(java.sql.Timestamp updateTime) {
    this.updateTime = updateTime;
  }


  public java.sql.Timestamp getDeleteTime() {
    return deleteTime;
  }

  public void setDeleteTime(java.sql.Timestamp deleteTime) {
    this.deleteTime = deleteTime;
  }

}
