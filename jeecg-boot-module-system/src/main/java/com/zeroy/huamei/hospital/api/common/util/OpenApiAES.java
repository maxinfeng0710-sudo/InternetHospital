package com.zeroy.huamei.hospital.api.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class OpenApiAES {

    private static final String AES = "AES";
    public static String CRYPT_KEY = "vYsuXUzgiTgjrOKk";
    public static String IV_STRING = "9YWdB8HLC3XdXcLI";

    @Value("${openapi.aes.key}")
    public void setCryptKey(String cryptKey){
        OpenApiAES.CRYPT_KEY = cryptKey;
    }
    @Value("${openapi.aes.iv}")
    public void setIvString(String ivString){
        OpenApiAES.IV_STRING = ivString;
    }

    /**
     * 加密
     *
     * @param content
     * @return
     */
    public static String encode(String content) {
        byte[] encryptedBytes;
        StringBuffer sb = new StringBuffer();
        try {
            byte[] byteContent = content.getBytes(StandardCharsets.UTF_8);
            byte[] enCodeFormat = CRYPT_KEY.getBytes();
            SecretKeySpec secretKeySpec = new SecretKeySpec(enCodeFormat, AES);
            byte[] initParam = IV_STRING.getBytes();
            IvParameterSpec ivParameterSpec = new IvParameterSpec(initParam);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
            encryptedBytes = cipher.doFinal(byteContent);
            for (int i = 0; i < encryptedBytes.length; i++) {
                String hex = Integer.toHexString(encryptedBytes[i] & 0xFF);
                if (hex.length() == 1) {
                    hex = '0' + hex;
                }
                sb.append(hex.toUpperCase());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

    /**
     * 解密
     *
     * @param content
     * @return
     */
    public static String decode(String content) {
        try {
            byte[] encryptedBytes = new byte[content.length() / 2];
            for (int i = 0; i < content.length() / 2; i++) {
                int high = Integer.parseInt(content.substring(i * 2, i * 2 + 1), 16);
                int low = Integer.parseInt(content.substring(i * 2 + 1, i * 2 + 2), 16);
                encryptedBytes[i] = (byte) (high * 16 + low);
            }
            byte[] enCodeFormat = CRYPT_KEY.getBytes();
            SecretKeySpec secretKey = new SecretKeySpec(enCodeFormat, AES);
            byte[] initParam = IV_STRING.getBytes();
            IvParameterSpec ivParameterSpec = new IvParameterSpec(initParam);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec);
            byte[] result = cipher.doFinal(encryptedBytes);
            return new String(result, StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) throws Exception {
        OpenApiAES.CRYPT_KEY = "vYsuXUzgiTgjrOKk";
        OpenApiAES.IV_STRING = "9YWdB8HLC3XdXcLI";

//        JSONObject body = new JSONObject();
//        body.put("xkId", "服务ID");
//        body.put("userId", "user222");
//        body.put("orderId", "order222");
//        body.put("personId", "person222");
//
//        body.put("productType", "DR");
//        body.put("personType", "JS");
//        body.put("orderId", "order222");
//        body.put("productType", "DR");
//        body.put("personId", "person222");
//        body.put("personType", "JS");
//        body.put("userId", "user222");
//        body.put("orderId", "order222");
//        body.put("productType", "DR");
//        body.put("personId", "person222");
//        body.put("personType", "JS");
//        System.out.println("加密后:" + encode(body.toJSONString()));
        System.out.println("解密后：" + decode("8E2EA6D897B4C52DE0D8F2A90625C6B6FC3490A6E70B15DCE94F42A6285451440FD2604D38B73A8C19B1AFFF6CBDF752F8AA20790E41F187766BA6E46C8EB01445D2EDAD373813861175E749F5D1921E0C18255F20208F4A43F037D5679BF6C792CDEA47A6D197074B9855C108D8A55B40EF85F91BF6A4BA985C315A7ADC895F62409C90D76EEDC10BDB043434A00871B968060DEA3B4A8836FA8FB0A7475D774A20142F836E2AA6385ED1FB32ACFCD53B5B78BF9DFCEC5F9D58373722C467E7CBB850DE96CD34C2EC9FB1A663283729317B1217E609007F6D6F161BF15D111E04859CEA1A81AF4DE2F8A7BFD9A2CEFEC4C907C6955524398E2436AA0550FC1E"));
    }

}
