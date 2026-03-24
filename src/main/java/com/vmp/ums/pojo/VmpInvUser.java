package com.vmp.ums.pojo;

import javax.persistence.*;

@Entity
@Table(name = "vmp_inv_user")
public class VmpInvUser {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "activity_id")
    private Long activityId;

    @Column(name = "invitation_user_id")
    private Long invitationUserId;

    @Column(name = "name")
    private String name;

    @Column(name = "phone_no")
    private String phoneNo;

    @Column(name = "id_card_no")
    private String idCardNo;

    @Column(name = "numeric_word")
    private String numericWord;

    @Column(name = "string_word")
    private String stringWord;

    @Column(name = "organization_name")
    private String organizationName;

    @Column(name = "data_rest")
    private String dataRest;

    @Column(name = "invitation_num")
    private Long invitationNum;

    @Column(name = "invitation_visits_num")
    private Long invitationVisitsNum;

    @Column(name = "share_num")
    private Long shareNum;

    @Column(name = "is_del")
    private Byte isDel;

    @Column(name = "created_at")
    private java.sql.Timestamp createdAt;

    @Column(name = "updated_at")
    private java.sql.Timestamp updatedAt;

    @Column(name = "create_by")
    private Long createBy;

    @Column(name = "update_by")
    private Long updateBy;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "invitation_register_num")
    private Long invitationRegisterNum;

    @Column(name = "invitation_wx_qr_code")
    private String invitationWxQrCode;

    @Column(name = "third_vote_verify_num")
    private Integer thirdVoteVerifyNum;

    @Column(name = "whitelist_id")
    private Long whitelistId;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getActivityId() {
        return this.activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public Long getInvitationUserId() {
        return this.invitationUserId;
    }

    public void setInvitationUserId(Long invitationUserId) {
        this.invitationUserId = invitationUserId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNo() {
        return this.phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getIdCardNo() {
        return this.idCardNo;
    }

    public void setIdCardNo(String idCardNo) {
        this.idCardNo = idCardNo;
    }

    public String getNumericWord() {
        return this.numericWord;
    }

    public void setNumericWord(String numericWord) {
        this.numericWord = numericWord;
    }

    public String getStringWord() {
        return this.stringWord;
    }

    public void setStringWord(String stringWord) {
        this.stringWord = stringWord;
    }

    public String getOrganizationName() {
        return this.organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getDataRest() {
        return this.dataRest;
    }

    public void setDataRest(String dataRest) {
        this.dataRest = dataRest;
    }

    public Long getInvitationNum() {
        return this.invitationNum;
    }

    public void setInvitationNum(Long invitationNum) {
        this.invitationNum = invitationNum;
    }

    public Long getInvitationVisitsNum() {
        return this.invitationVisitsNum;
    }

    public void setInvitationVisitsNum(Long invitationVisitsNum) {
        this.invitationVisitsNum = invitationVisitsNum;
    }

    public Long getShareNum() {
        return this.shareNum;
    }

    public void setShareNum(Long shareNum) {
        this.shareNum = shareNum;
    }

    public Byte getIsDel() {
        return this.isDel;
    }

    public void setIsDel(Byte isDel) {
        this.isDel = isDel;
    }

    public java.sql.Timestamp getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(java.sql.Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public java.sql.Timestamp getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(java.sql.Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getCreateBy() {
        return this.createBy;
    }

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }

    public Long getUpdateBy() {
        return this.updateBy;
    }

    public void setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
    }

    public Long getTenantId() {
        return this.tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }

    public Long getInvitationRegisterNum() {
        return this.invitationRegisterNum;
    }

    public void setInvitationRegisterNum(Long invitationRegisterNum) {
        this.invitationRegisterNum = invitationRegisterNum;
    }

    public String getInvitationWxQrCode() {
        return this.invitationWxQrCode;
    }

    public void setInvitationWxQrCode(String invitationWxQrCode) {
        this.invitationWxQrCode = invitationWxQrCode;
    }

    public Integer getThirdVoteVerifyNum() {
        return this.thirdVoteVerifyNum;
    }

    public void setThirdVoteVerifyNum(Integer thirdVoteVerifyNum) {
        this.thirdVoteVerifyNum = thirdVoteVerifyNum;
    }

    public Long getWhitelistId() {
        return this.whitelistId;
    }

    public void setWhitelistId(Long whitelistId) {
        this.whitelistId = whitelistId;
    }
}
