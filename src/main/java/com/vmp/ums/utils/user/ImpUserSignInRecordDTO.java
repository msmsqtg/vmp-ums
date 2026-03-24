package com.vmp.ums.utils.user;

import lombok.Data;

@Data
public class ImpUserSignInRecordDTO {
    private Integer uid;
    private String phone;
    private String name;
    private Integer qty;
    private String createTime;
    private Integer accountId;
    private Integer type;
    private String agentCode;
    private String agentName;
    private String agentPhone;
    private String agentOrg;
    private String shareUserPhone;
    private String shareUserName;
    private String helpUserName;
    private String helpUserPhone;
    private String leaderName;
    private String leaderPhone;
}
