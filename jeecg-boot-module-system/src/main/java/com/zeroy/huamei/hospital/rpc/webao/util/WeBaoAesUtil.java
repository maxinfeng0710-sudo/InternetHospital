package com.zeroy.huamei.hospital.rpc.webao.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;


@Slf4j
public class WeBaoAesUtil {
    private static final String ALGORITHM_AES = "AES";

    /**
     * 加密
     */
    public static String encryptAes(String key, String data) throws Exception {
        SecretKey secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), ALGORITHM_AES);
        Cipher cipher = Cipher.getInstance(ALGORITHM_AES);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }
    /**
     * 解密
     */
    public static String decryptAes(String key, String encryptedData) throws Exception {
        SecretKey secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), ALGORITHM_AES);
        Cipher cipher = Cipher.getInstance(ALGORITHM_AES);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        // 解码Base64
        byte[] decodedData = Base64.getDecoder().decode(encryptedData);
        // 解密
        byte[] decryptedData = cipher.doFinal(decodedData);
        return new String(decryptedData, StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        System.out.println(decryptAes("6B32653A28DC7440E44245588A784D95", "mwRlcJtOv0aYhB1W/PeCX+gWSoesZ1GRlN1G9oeoO31JQ668UMt7V4XaE7y4oFyrWzyryY9aixt5t3ydqucYTGcQOlS/VKsYa01p54\n" +
                "9eDjCB3aYW12CzcxUY6q++XKLumf71KePMCeMxm0uyJD2BAu/arzNx6NvTrepWkJ9wkCj76h68q76a79dBuujN9oN8mKOlBLjWZhOBPjvOsSD+Bp7FL7QcKXthaw3OuoZYP82lLY3iNhSzJQs4tcCm66mESNLc6ffDWwMEIGRKvIzt5Tut0/i8gskAst8BO/r3gg6cxVd8Xh8wfaUheYIkTrr3F3gLbqZ8y7Ikcsr2cpcFz9md0xQtPujnetR2V7U7d96UbzTBBakI0HcgosOPZZEvy/ZWRkIC5/QwC12gBC69psEvXlrAWQBHtoHSDl1ndzx3z7EOJLswtugM9q6Ltp2Li4qUxRPz5VkfFpi6XKgxOdK6l7WiAdQwQB8zSSw78nGWeaYlPjnXPTBq1UbPlWs7TciqsL6IZmezVM9hfXc6xA=="));
    }

}
