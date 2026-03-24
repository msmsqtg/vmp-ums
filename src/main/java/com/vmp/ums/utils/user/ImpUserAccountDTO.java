package com.vmp.ums.utils.user;

import lombok.Data;

import java.util.Date;

@Data
public class ImpUserAccountDTO {
    private String name;
    private Integer qty;
    private Integer type;
    private String openid;
    private String agentCode;
    private String phone;
    private String createDate;
}
