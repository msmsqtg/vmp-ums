package com.vmp.ums.utils.wx;
import org.apache.commons.codec.binary.Base64;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.Security;

@Service
public class WxMiniDataService {
    public String getData(String sessionKey, String encryptedData, String iv) {
        // 1. 解密
        String data = decryptData(sessionKey, encryptedData, iv);
        return data;
    }

    private String decryptData(String sessionKey, String encryptedData, String iv) {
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