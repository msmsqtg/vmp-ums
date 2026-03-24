package com.vmp.ums.utils.user;

import lombok.Data;

@Data
public class ImpUserXboxLoginDTO {
    private String redirectUrl;
    private String openid;
    private int activityType;
    private long agentId;
    private String phone;
}
