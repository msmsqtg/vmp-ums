package com.vmp.ums.pojo;


public class ImpActivityUserParentInfo {

  private long id;
  private long activityUserId;
  private long activityUserType;
  private long inviterId;
  private java.sql.Timestamp createTime;
  private java.sql.Timestamp updateTime;
  private java.sql.Timestamp deleteTime;
  private long isDel;
  private String agentCode;
  private String agentName;
  private String agentPhone;
  private String agentOrg;
  private String agentOpenid;


  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }


  public long getActivityUserId() {
    return activityUserId;
  }

  public void setActivityUserId(long activityUserId) {
    this.activityUserId = activityUserId;
  }


  public long getActivityUserType() {
    return activityUserType;
  }

  public void setActivityUserType(long activityUserType) {
    this.activityUserType = activityUserType;
  }


  public long getInviterId() {
    return inviterId;
  }

  public void setInviterId(long inviterId) {
    this.inviterId = inviterId;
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


  public long getIsDel() {
    return isDel;
  }

  public void setIsDel(long isDel) {
    this.isDel = isDel;
  }


  public String getAgentCode() {
    return agentCode;
  }

  public void setAgentCode(String agentCode) {
    this.agentCode = agentCode;
  }


  public String getAgentName() {
    return agentName;
  }

  public void setAgentName(String agentName) {
    this.agentName = agentName;
  }


  public String getAgentPhone() {
    return agentPhone;
  }

  public void setAgentPhone(String agentPhone) {
    this.agentPhone = agentPhone;
  }


  public String getAgentOrg() {
    return agentOrg;
  }

  public void setAgentOrg(String agentOrg) {
    this.agentOrg = agentOrg;
  }


  public String getAgentOpenid() {
    return agentOpenid;
  }

  public void setAgentOpenid(String agentOpenid) {
    this.agentOpenid = agentOpenid;
  }

}
