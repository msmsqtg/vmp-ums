package com.vmp.ums.utils.user;

import lombok.Data;

@Data
public class ImpUserSignInReqDTO {
//    解开校验步数用
    private String sessionKey;//sessionKey
    private String iv;//偏移量
    private String encryptedData;//密文
    
//    private Integer qty;//步数
}
