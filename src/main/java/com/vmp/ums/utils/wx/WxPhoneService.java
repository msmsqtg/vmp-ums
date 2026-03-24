package com.vmp.ums.utils.wx;
import org.apache.commons.codec.binary.Base64;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.Security;

@Service
public class WxPhoneService {
    public String getPhoneNumber(String sessionKey, String encryptedData, String iv) {
        // 1. 解密手机号
        String phoneNumber = decryptPhoneNumber(sessionKey, encryptedData, iv);
        return phoneNumber;
    }

    private String decryptPhoneNumber(String sessionKey, String encryptedData, String iv) {
        try {
            Security.addProvider(new BouncyCastleProvider());
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS7Padding");
            SecretKeySpec keySpec = new SecretKeySpec(Base64.decodeBase64(sessionKey), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(Base64.decodeBase64(iv));
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            byte[] decodedData = cipher.doFinal(Base64.decodeBase64(encryptedData));
            return new String(decodedData);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}