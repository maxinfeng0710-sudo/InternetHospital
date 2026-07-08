package com.zeroy.huamei.hospital.api.prescriptionCenter.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.rpc.prescriptionCenter.dto.PrescriptionCenterUploadDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Slf4j
@Component
public class PrescriptionCenterAES {

    private static final String AES = "AES";
    private static String CRYPT_KEY = "5c50519286334cf5ad76868556e677c9";
    private static String IV_STRING = "9fa3d0bbffca4073";

    @Value("${prescription-center.aes.key}")
    public void setCryptKey(String cryptKey){
        PrescriptionCenterAES.CRYPT_KEY = cryptKey;
    }
    @Value("${prescription-center.aes.iv}")
    public void setIvString(String ivString){
        PrescriptionCenterAES.IV_STRING = ivString;
    }

    /**
     * 加密
     *
     * @param list
     * @return
     */
    public static String encode(List list) {
        String content = JSONArray.parseArray(JSONObject.toJSONString(list)).toJSONString();
        log.info("AES:{}", content);
        try {
            // 使用AES算法创建SecretKey对象
            SecretKey secretKey = new SecretKeySpec(CRYPT_KEY.getBytes(StandardCharsets.UTF_8), AES);

            // 创建AES密码器，并指定加密模式（CBC）和填充模式（PKCS5Padding）
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

            // 使用初始向量创建一个IvParameterSpec对象
            IvParameterSpec ivSpec = new IvParameterSpec(IV_STRING.getBytes(StandardCharsets.UTF_8));

            // 初始化密码器为加密模式
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

            // 执行加密
            byte[] encryptedBytes = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));

            // 使用Base64对加密结果进行编码
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return content;
    }

    /**
     * 加密
     */
    public static String encode(PrescriptionCenterUploadDTO dto) {
        String content = JSONObject.parseObject(JSONObject.toJSONString(dto)).toJSONString();
        log.info("AES:{}", content);
        try {
            // 使用AES算法创建SecretKey对象
            SecretKey secretKey = new SecretKeySpec(CRYPT_KEY.getBytes(StandardCharsets.UTF_8), AES);

            // 创建AES密码器，并指定加密模式（CBC）和填充模式（PKCS5Padding）
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

            // 使用初始向量创建一个IvParameterSpec对象
            IvParameterSpec ivSpec = new IvParameterSpec(IV_STRING.getBytes(StandardCharsets.UTF_8));

            // 初始化密码器为加密模式
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

            // 执行加密
            byte[] encryptedBytes = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));

            // 使用Base64对加密结果进行编码
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return content;
    }

    /**
     * 加密
     *
     * @param content
     * @return
     */
    public static String encode(String content) {
        try {
            // 使用AES算法创建SecretKey对象
            SecretKey secretKey = new SecretKeySpec(CRYPT_KEY.getBytes(StandardCharsets.UTF_8), AES);

            // 创建AES密码器，并指定加密模式（CBC）和填充模式（PKCS5Padding）
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

            // 使用初始向量创建一个IvParameterSpec对象
            IvParameterSpec ivSpec = new IvParameterSpec(IV_STRING.getBytes(StandardCharsets.UTF_8));

            // 初始化密码器为加密模式
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

            // 执行加密
            byte[] encryptedBytes = cipher.doFinal(content.getBytes(StandardCharsets.UTF_8));

            // 使用Base64对加密结果进行编码
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return content;
    }

    /**
     * 解密
     *
     * @param content
     * @return
     */
    public static String decode(String content) {
        try {
            // 使用AES算法创建SecretKey对象
            SecretKey secretKey = new SecretKeySpec(CRYPT_KEY.getBytes(StandardCharsets.UTF_8), AES);

            // 创建AES密码器，并指定解密模式
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

            // 使用初始向量创建一个IvParameterSpec对象
            IvParameterSpec ivSpec = new IvParameterSpec(IV_STRING.getBytes(StandardCharsets.UTF_8));

            // 解码Base64字符串为字节数组
            byte[] encryptedBytes = Base64.getDecoder().decode(content);

            // 初始化密码器为解密模式
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

            // 执行解密
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            // 将解密后的字节数组转换为原始字符串
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) throws Exception {
        PrescriptionCenterAES.CRYPT_KEY = "vYsuXUzgiTgjrOKk";
        PrescriptionCenterAES.IV_STRING = "9YWdB8HLC3XdXcLI";

        JSONArray data = new JSONArray();
        JSONObject d1 = new JSONObject();
        d1.put("Code", "123123");
        d1.put("Name", "Bob");
        d1.put("Address", "银川市");

        JSONObject d2 = new JSONObject();
        d2.put("Code", "464776");
        d2.put("Name", "Hello");
        d2.put("Address", "北京市");

        data.add(d1);
        data.add(d2);

        String json_str = data.toJSONString();

        log.info("json_str:{}", json_str);
        String encodeData = encode(json_str);
        log.info("加密后:" + encodeData);
        String decodeData = decode(encodeData);
        log.info("解密后：" + decodeData);




    }

}
