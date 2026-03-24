package com.vmp.ums.utils.user;

import lombok.Data;

@Data
public class ImpUserLoginDTO {
    private long impId;//活动id
    private int sourceType;//用户来源类型 1 微信小程序 2 微信公众号
    private String code;//小程序获取Openid的code
    private long teamLeaderId;//团长id,统计团长团员用
    private long agentId;//代理人id


    //接收代理人白名单登录的参数,需要验证代理人是否在白名单中
    private String name;//代理人姓名
    private String phoneNo;//代理人手机号
    private String idCardNo;//代理人身份证号
    private String VerificationCode;//验证码
    private String numericWord;//数字编码
    private String stringWord;//字符串
    private String organizationName;//机构名称
}
