package com.vmp.ums.utils.user;

import lombok.Data;

@Data
public class ImpUserInfoUpdateDTO {
    private String nickname;//健步走打卡用户名
    private String phone;
    private String profilePhoto;
    //健步走新增入参
    private Integer inviterId;//邀请人id,代理人或者本系统用户
    private Integer inviterType;//邀请人类型 1 代理人 2 活动用户
    //唯一码
    private String inviteCode;//邀请人唯一码
}
