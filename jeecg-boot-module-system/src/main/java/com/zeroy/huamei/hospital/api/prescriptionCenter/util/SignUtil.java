package com.zeroy.huamei.hospital.api.prescriptionCenter.util;

import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.TreeSet;

@Slf4j
public class SignUtil {

    public static boolean checkSign(JSONObject param, String sign) {
        String generateSign = generateSign(param);
        return generateSign.equals(sign);
    }


    public static String generateSign(JSONObject param) {
        // 1.参数key排序
        TreeSet<String> paramKeys = new TreeSet<>(param.keySet());
        log.info("allParam : " + paramKeys);

        // 2.拼接签名原文（null值不参与签名）
        StringBuilder source = new StringBuilder();
        for (String paramKey : paramKeys) {
            if (param.getString(paramKey) == null) {
                continue;
            }
            source.append(paramKey);
            source.append("=");
            source.append(param.getString(paramKey));
            source.append("&");
        }
        source = source.deleteCharAt(source.length() - 1);
        log.info("source : " + source);

        // 3.md5
        return SecureUtil.md5(source.toString());
    }

    public static String generateSign(StringBuilder source) {
        log.info("source : " + source);
        return SecureUtil.md5(source.toString());
    }

}
