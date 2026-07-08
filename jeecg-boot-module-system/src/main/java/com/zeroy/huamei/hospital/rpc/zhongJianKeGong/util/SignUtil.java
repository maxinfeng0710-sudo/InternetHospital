package com.zeroy.huamei.hospital.rpc.zhongJianKeGong.util;

import cn.hutool.crypto.SecureUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SignUtil {

    public static String APP_SECRET;

    @Value("${zhongJian.app-secret}")
    public void setCryptKey(String appSecret){
        SignUtil.APP_SECRET = appSecret;
    }

    public static String sign(String clientCode, String nonce, long timestamp) {
        String content = clientCode + "\n" + nonce + "\n" + APP_SECRET + "\n" + timestamp + "\n";
        return SecureUtil.md5(content);
    }

    public static void main(String[] args) {
        SignUtil.APP_SECRET = "bGP19orG9JTOmCEBrj5MXibYq0FLXT";
        System.out.println(sign("clientCode", "nonce", 1L));
    }

}
