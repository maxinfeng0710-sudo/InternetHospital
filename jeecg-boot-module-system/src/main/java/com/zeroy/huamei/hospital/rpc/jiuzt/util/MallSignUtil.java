package com.zeroy.huamei.hospital.rpc.jiuzt.util;

import com.zeroy.huamei.common.ConstantUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.MD5Util;

import java.nio.charset.StandardCharsets;

/**
 * 调用九州通接口，签名工具类
 *
 * @author lty
 */
@Slf4j
public class MallSignUtil {

    // 签名：
    // 生成方式：appKey + mobile + secret + time
    // 按照顺序拼接字段对应的值，进行MD5加密,生成后的32位字符串为sign
    // 签名方法参见本文档：getMd5Sign
    // secret ：开放商城分配的应用secret
    // test环境-伊好secret：434ddd7f040b4c04b8c90679c41b5415

    public static String getSign(String mobile, Long time) {
        if (mobile == null) {
            mobile = "";
        }
        String str = ConstantUtil.JIUZT_APP_KEY + mobile + ConstantUtil.JIUZT_USER_SECRET + time;
        return MD5Util.MD5Encode(str, StandardCharsets.UTF_8.name());
    }



    public static void main(String[] args) throws Exception {
        Long t = System.currentTimeMillis();
        ConstantUtil.JIUZT_APP_KEY = "cf2c77f98a7d4ed9a17bfc2d1bfa8409";
        ConstantUtil.JIUZT_USER_SECRET = "8be77f2535b844679f7e9cf629ee3557";
        System.out.println(ConstantUtil.JIUZT_APP_KEY);
        System.out.println(t);
        System.out.println(getSign(null, t));
    }
}
