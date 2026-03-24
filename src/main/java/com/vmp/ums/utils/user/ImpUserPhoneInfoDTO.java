package com.vmp.ums.utils.user;

import lombok.Data;

@Data
public class ImpUserPhoneInfoDTO {
    private String sessionKey;//sessionKey
    private String iv;//偏移量
    private String encryptedData;//密文
}
