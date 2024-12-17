package kk.lanluyu.projecthelper.core.util;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * 用于单点登录对接的AES加密解密
 * @author zzh
 * @date 2024-06-27
 */
public class AesEncodeUtil {

    private static final String SECRET_KEY_STR = "1234567123456789";
    private static final String AES = "AES";

    // 使用AES密钥加密
    public static String encrypt(String plainText) throws Exception {
        Cipher cipher = Cipher.getInstance(AES);
        //生成加密解密需要的Key
        SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY_STR.getBytes(), AES);
        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());
        return Base64.encodeBase64URLSafeString(encryptedBytes);
    }

    // 使用AES密钥解密
    public static String decrypt(String encryptedText) {
        try{
            Cipher cipher = Cipher.getInstance(AES);
            SecretKeySpec keySpec = new SecretKeySpec(SECRET_KEY_STR.getBytes(), AES);
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decryptedBytes = cipher.doFinal(Base64.decodeBase64(encryptedText));
            return new String(decryptedBytes);
        }catch (Exception e){
            return encryptedText;
        }
    }

}
