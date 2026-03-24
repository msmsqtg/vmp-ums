package com.vmp.ums.utils.user;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class ImpUserAccountInfoDTO {//跑马灯用
    private String name;//姓名
    private String phone;//手机号
    private Timestamp createTime;//描述文字，比如1分钟前
}
