package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util;

import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.symmetric.AES;

public class AesUtil {

    /**
     * 加密
     * @param jsonStr 明文JSON字符串
     * @param key 密钥
     * @param ivStr 偏移量
     */
    public static String encrypt(String jsonStr, String key, String ivStr) {
        AES aes = new AES(Mode.CBC, Padding.PKCS5Padding, key.getBytes(), ivStr.getBytes());
        return aes.encryptHex(jsonStr);
    }

    /**
     * 解密
     * @param str 密文
     * @param key 密钥
     * @param ivStr 偏移量
     */
    public static String decrypt(String str, String key, String ivStr) {
        AES aes = new AES(Mode.CBC, Padding.PKCS5Padding, key.getBytes(), ivStr.getBytes());
        return aes.decryptStr(str);
    }


    public static void main(String[] args) {
        System.out.printf( encrypt("{\"requestId\":\"1fe71bfa-b920-44ed-ae8f-14dc5fc83651\",\"diagId\":\"1910147214143983617\",\"userId\":\"15770000019\",\"timestamp\":\"2025-05-03 15:40:26\"}",
                "4c3fa70c3c112f92ee7ec4fda38fcabf","179a6527f6311019"));
    }
}
