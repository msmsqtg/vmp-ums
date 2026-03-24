package com.vmp.ums.utils.user;

import lombok.Data;

@Data
public class ImpUserXboxLoginApiDTO {
    private String redirectUrl;
    private String uid;
    private int activityType;
    private long agentId;
    private String phone;
}
