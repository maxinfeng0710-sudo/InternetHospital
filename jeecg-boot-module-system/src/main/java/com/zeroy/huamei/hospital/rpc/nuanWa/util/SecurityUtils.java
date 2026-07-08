package com.zeroy.huamei.hospital.rpc.nuanWa.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.zeroy.huamei.hospital.rpc.nuanWa.dto.BizContentDTO;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.*;

@Slf4j
public class SecurityUtils {

    /**
     * ⽣成参数签名
     */
    public static String generateSign(BizContentDTO bizContent, String timestamp, String secret) {
        JSONObject dataJsonObject;
        try {
            String dataJsonStr = JSON.toJSONString(bizContent);
            dataJsonObject = JSON.parseObject(dataJsonStr, Feature.OrderedField);
        } catch (Exception e) {
            throw new RuntimeException("data参数格式有误,data:" + bizContent);
        }
        dataJsonObject.put("timestamp", timestamp);
        String genSign = "";
        try {
            Map<String, Object> map = new HashMap<>(dataJsonObject);
            StringBuilder stringBuilder = new StringBuilder();
            //将map放⼊treeMap进⾏升序排序
            TreeMap<String, Object> treeMap = sortMap(map);
            String treeMapStr = JSONObject.toJSONString(treeMap);
            stringBuilder.append(treeMapStr);
            //将私钥加在排好序的map字符串后
            String orgStr = stringBuilder.append(secret).toString();
            log.info("排序后的字符串：{}", orgStr);
            //指定编码格式
            genSign = SecurityUtils.md5(orgStr);
            //log.info("加签密⽂：{}", genSign);
        } catch (Exception e) {
            log.error("加签失败", e);
        }
        return genSign;
    }

    /**
     * AES 加密
     *
     * @param content
     * @param key
     * @return
     */
    public static String encryptAES(BizContentDTO content, String key) {
        try {
            String text = JSON.toJSONString(JSONObject.parseObject(JSON.toJSONString(content)), SerializerFeature.WriteClassName);
            // 如果不做上面的转化，则转成后的json会携带 @type 类型
            // String text = JSON.toJSONString(content, SerializerFeature.WriteClassName);
            Cipher cipher = SecurityUtils.getAesCipher(key, Cipher.ENCRYPT_MODE);
            byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));
            return new String(Base64.getEncoder().encode(encrypted), "UTF-8");
        } catch (Exception e) {
            log.error("[CommonTool][encryptAES]异常", e);
            throw new RuntimeException(e);
        }
    }

    private static TreeMap sortMap(Map<String, Object> map) {
        TreeMap treeMap = new TreeMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() instanceof Map) {
                TreeMap<String, Object> subTreeMap = sortMap((Map) entry.getValue());
                treeMap.put(entry.getKey(), subTreeMap);
            } else {
                treeMap.put(entry.getKey(), entry.getValue());
            }
        }
        return treeMap;
    }

    private static Cipher getAesCipher(String key, int mode) {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            //需⼿动指定 SecureRandom 随机数⽣成规则，否则在Linux上可能⽣成随机key
            SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
            secureRandom.setSeed(key.getBytes());
            keyGenerator.init(128, secureRandom);
            SecretKey secretKey = keyGenerator.generateKey();
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(mode, secretKey);
            return cipher;
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * MD5运算
     */
    private static String md5(String content) {
        try {
            byte[] ret = MessageDigest.getInstance("MD5").digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder md5Content = new StringBuilder(new BigInteger(1, ret).toString(16));
            int length = md5Content.length();
            for (int i = 0; i < 32 - length; i++) {
                md5Content.insert(0, "0");
            }
            return md5Content.toString();
        } catch (Exception e) {
            log.error("[CommonTool][md5]异常 e={}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }


}
