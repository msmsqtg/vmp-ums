package com.vmp.ums.utils.user;

import lombok.Data;

@Data
public class ImpUserSignInDataBO {
    private Integer type;
    private Integer qty;
    private Integer helpUserId;
    //助力需要指定向谁助力
    private Integer accountId;
}
