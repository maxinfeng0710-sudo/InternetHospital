package com.zeroy.huamei.common.wx;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class WeChatTokenFactory {

    private static final Map<WeChatBizType, String> APP_ID;
    private static final Map<WeChatBizType, String> APP_SECRETS;
    private static final Map<WeChatBizType, Long> TOKEN_EXPIRES_TIME;
    private static final Map<WeChatBizType, String> TOKENS;

    static {
        APP_ID = new HashMap<>();
        APP_SECRETS = new HashMap<>();
        TOKEN_EXPIRES_TIME = new HashMap<>();
        TOKENS = new HashMap<>();

        APP_ID.put(WeChatBizType.PATIENT, "wx7a5aad7cd971387c");
        APP_SECRETS.put(WeChatBizType.PATIENT, "2d6b46120a05a7d423a08a2b078cc66e");
        TOKEN_EXPIRES_TIME.put(WeChatBizType.PATIENT, 0L);
        TOKENS.put(WeChatBizType.PATIENT, null);

        APP_ID.put(WeChatBizType.DOCTOR, "wxfe8cd8c83e6c477f");
        APP_SECRETS.put(WeChatBizType.DOCTOR, "81a3e0c7db172da096dd944af21b185f");
        TOKEN_EXPIRES_TIME.put(WeChatBizType.DOCTOR, 0L);
        TOKENS.put(WeChatBizType.DOCTOR, null);

    }

    public static String getId(WeChatBizType type) {
        return APP_ID.get(type);
    }

    public static String getSecret(WeChatBizType type) {
        return APP_SECRETS.get(type);
    }

    public static void resetToken(WeChatBizType type) {
        TOKEN_EXPIRES_TIME.put(type, 0L);
        TOKENS.put(type, null);
    }

    public static String getToken(WeChatBizType type) throws Exception {
        if (TOKEN_EXPIRES_TIME.get(type) < System.currentTimeMillis()) {
            TOKENS.put(type, applyToken(type));
        }
        return TOKENS.get(type);
    }

    // 获取access_token
    private static String applyToken(WeChatBizType type) throws Exception {
        String url = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=" + APP_ID.get(type) + "&secret=" + APP_SECRETS.get(type);
        String resp = HttpUtil.get(url);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            log.error("微信接口获取token失败，{}", resp);
            throw new Exception("微信接口获取token失败，" + resp);
        }
        JSONObject res = JSONObject.parseObject(resp);
        if (!res.containsKey("access_token")) {
            log.error("微信接口获取token失败，{}", res.toJSONString());
            throw new Exception("微信接口获取token失败，" + res.toJSONString());
        }
        log.info("applyToken:{}", resp);
        // 设定token过期时间：在企业微信设置的过期时间提前30秒过期。
        TOKEN_EXPIRES_TIME.put(type, System.currentTimeMillis() + res.getLongValue("expires_in") * 1000 - 30 * 1000);
        return res.getString("access_token");
    }
}
