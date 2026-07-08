package com.zeroy.huamei.hospital.api.jiuzt.util;

import com.zeroy.huamei.common.ConstantUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.MD5Util;

import java.nio.charset.StandardCharsets;

/**
 * 向九州通提供的接口，签名工具类
 * @author lty
 */
@Slf4j
public class SignUtil {

    public static String getSign(Long time) {
        String str = ConstantUtil.JIUZT_APP_KEY + ConstantUtil.JIUZT_USER_SECRET + time;
        return MD5Util.MD5Encode(str, StandardCharsets.UTF_8.name());
    }
}
