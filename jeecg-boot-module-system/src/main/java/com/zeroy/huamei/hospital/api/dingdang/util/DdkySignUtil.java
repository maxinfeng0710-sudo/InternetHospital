package com.zeroy.huamei.hospital.api.dingdang.util;

import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.util.StringUtils;

/**
 * 叮当签名校验工具类
 */
public class DdkySignUtil {

    /**
     * 校验签名是否正确
     */
    public static boolean verifySign(String appId, String cmd, String paramJson,
                                     Long timestamp, String v, String appSecret, String sign) {
        // 1. 拼接签名原文
        StringBuilder sb = new StringBuilder();
        sb.append("appId").append(appId);

        // cmd 非空才拼接
        if (StringUtils.hasText(cmd)) {
            sb.append("cmd").append(cmd);
        }

        sb.append("paramJson").append(paramJson)
                .append("timestamp").append(timestamp)
                .append("v").append(v);

        // 2. 拼接 appSecret
        String signSource = sb.append(appSecret).toString();

        // 3. MD5 大写
        String calcSign = DigestUtils.md5Hex(signSource).toUpperCase();

        // 4. 对比签名
        return sign.equals(calcSign);
    }
}
