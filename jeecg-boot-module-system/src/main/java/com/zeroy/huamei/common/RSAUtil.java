package com.zeroy.huamei.common;

import org.springframework.beans.factory.annotation.Value;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class RSAUtil {

    public static String PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAgjoCNBHlFU8ehLT/3jrtdHarC5gvL2fiKJAscc5M56m/OL4MOB/4rKuC2rD1VF1ZD3aOTRPajs3VhOp5FlYb4kmkG9SoKyuH2kPUpc4VjGHiEUqh7JmzOG4sD1Vw25IonTZQHGh+l61r6ERC6tehW5NzyF2UcnvbhuwRJ8K1ig3hRWS+YJ31VwaTasJ2Rbew4yT3LZZX/XztG6ZYw5/VFWokpPaM2RTIvgkepomzzSef5D88/1WrFwGVOTQEm5rfZBJMvixrkV3dHoFLqQRW6W8HpURIckG0pQ25q3CglvmVTvG5DdmkzSd0abboO109+52Wz6WgzxawbRZseT4kRQIDAQAB";
    public static String PRIVATE_KEY = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCCOgI0EeUVTx6EtP/eOu10dqsLmC8vZ+IokCxxzkznqb84vgw4H/isq4LasPVUXVkPdo5NE9qOzdWE6nkWVhviSaQb1KgrK4faQ9SlzhWMYeIRSqHsmbM4biwPVXDbkiidNlAcaH6XrWvoRELq16Fbk3PIXZRye9uG7BEnwrWKDeFFZL5gnfVXBpNqwnZFt7DjJPctllf9fO0bpljDn9UVaiSk9ozZFMi+CR6mibPNJ5/kPzz/VasXAZU5NASbmt9kEky+LGuRXd0egUupBFbpbwelREhyQbSlDbmrcKCW+ZVO8bkN2aTNJ3Rptug7XT37nZbPpaDPFrBtFmx5PiRFAgMBAAECggEAbO1cnnVBavuNCW/kfdxIdpw0IjSfc0WvlEJUCrWG+lewDSRaUC/d74BeqdJOwsx6DEccbDhpHf3p1Y3Szu4j0LnMPUM5jzKQJe+K1U12FMBjOhd1LdS6Zj8xN3o+NkshEa82fyyghvqWQeenGYxX+aNyu2wbGU+kpkybZOimtNwHkY3HbLbX/LAoE2R0K5l1cUvLTbQv4j5U9fovng5hS6dm8MAyLpyjV0mv/j+9ngzTb1CLDqtanqsRQsARH7nNgN9iz2ACIWwU6oioQmfkQJ12ugL0XLrE7Xic7SHUpFzUPf0+CsrktCbFHA513589ZWmtHF076XnTvMhQynspGQKBgQDORwo8Jt9XM1C7LEe/gNgkNb9FxLCzAwIH5tTuXx8O5CnFWdeMeuTdkCIh2l4FDLM+o6XcHY+MtoQrZk78lohV2EQHQR23upaksaAFySwSfEIyi8GpfoytGn/v+OsZjNFpDhSdd7PHZtAeR18TLVQJcIst8PjPZo/oV7Oy1HA/6wKBgQChngYbn5Yw4eQEoTzukOETj+Lrv+31fx3J4qh2K1BxVp4WRcrAE7JmDoF5cw8X8JdEZoKiQZmxDVjBFDP7oGkyiBMu9PXjcDIuNFjSOx1S/DMons/qv16uypwV51ErJH0lNQqrChS4Dbdkd5nBGEk8Stq7QfxT/zDzXx/rDHNQjwKBgQCu4ZeRy7sJ6N2G8lGZ0BhvCooxEkJkYiZ0oITh2w8vxsyLHlIaLY6fMTVe0g1n5o6IiqFxbjZnq81+JezNRKotbX6vT8tsGurgkh8DCL0upt5QkCAOHNYTZCYXQ0e+j55ynJdpsTRf15CWOxgl4AYhQqMcvfGTlHZpGwGkmWrZJQKBgF75j1tSWB+Xz7iMzFLh3vLw/ohN/NflAKtwQFFZOOex4Cr0jqZ7rL3ezmWBoSAPacVvfFs/s8LhNgQZDEdVyBxC7QsONyWV/Fc8uemphZ0LykCXu1WXalvLgxg4HHH++nAQEJnczbovjVNEGZ3o2LjOwGWE7HSsJacPgqFNasKvAoGBAKTA//7xEZ1bl631D2gyYW3NTF6yPC7WfHywew59SukPOgiMzLCwfShk3B7dBn8lGmNJCuXla3J2QIlkvfq86rjiP4YgXGyoM4wqWVoqU4UjueXv8RbIn6+tCqUGaRt0/QddsZB5q7JsbNtLMGmnAT69wa2S/Op1sGgw1Fgm53J4";

    @Value("${rsa.public-key}")
    public void setPublicKey(String publicKey){
        RSAUtil.PUBLIC_KEY = publicKey;
    }

    @Value("${rsa.private-key}")
    public void setPrivateKey(String privateKey){
        RSAUtil.PRIVATE_KEY = privateKey;
    }

    // 生成RSA公私钥对并返回Base64编码的字符串
    //public static KeyPair generateKeyPair() throws Exception {
    //    KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
    //    keyPairGenerator.initialize(2048); // 指定密钥长度，一般为2048位或更高
    //    return keyPairGenerator.generateKeyPair();
    //}

    // 使用公钥加密明文并返回Base64编码的密文
    public static String encrypt(String plaintext, String publicKey) throws Exception {
        byte[] publicKeyBytes = Base64.getDecoder().decode(publicKey);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey rsaPublicKey = keyFactory.generatePublic(keySpec);

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey);

        byte[] encryptedBytes = cipher.doFinal(plaintext.getBytes("UTF-8"));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    // 使用公钥加密明文并返回Base64编码的密文
    public static String encrypt(String plaintext) throws Exception {
        byte[] publicKeyBytes = Base64.getDecoder().decode(PUBLIC_KEY);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey rsaPublicKey = keyFactory.generatePublic(keySpec);

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey);

        byte[] encryptedBytes = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    // 使用私钥解密密文并返回明文
    public static String decrypt(String ciphertext) {
        try {
            byte[] privateKeyBytes = Base64.getDecoder().decode(PRIVATE_KEY);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PrivateKey rsaPrivateKey = keyFactory.generatePrivate(keySpec);

            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(Cipher.DECRYPT_MODE, rsaPrivateKey);

            byte[] encryptedBytes = Base64.getDecoder().decode(ciphertext);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return ciphertext;
        }
    }

    public static void main(String[] args) throws Exception {
        // 生成RSA公私钥对
        //KeyPair keyPair = generateKeyPair();
        //PublicKey publicKey = keyPair.getPublic();
        //PrivateKey privateKey = keyPair.getPrivate();

        // 将公私钥转换为Base64编码的字符串
        //String publicKeyStr = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        //String privateKeyStr = Base64.getEncoder().encodeToString(privateKey.getEncoded());

        //System.out.println("公钥:\n" + publicKeyStr);
        //System.out.println("私钥:\n" + privateKeyStr);

        // 加密和解密示例
        String plaintext = "104";
        String encryptedText = encrypt(plaintext);
        System.out.println("加密后的文本:\n" + encryptedText);

        String decryptedText = decrypt(encryptedText);
        System.out.println("解密后的文本:\n" + decryptedText);
    }
}
