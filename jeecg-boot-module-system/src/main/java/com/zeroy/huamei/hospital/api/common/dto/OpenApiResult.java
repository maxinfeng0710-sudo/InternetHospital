package com.zeroy.huamei.hospital.api.common.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class OpenApiResult {
    private String msg;
    private Integer code;
    private Long timestamp;

    protected OpenApiResult() {
    }

    public static OpenApiResult success() {
        OpenApiResult result = new OpenApiResult();
        result.setTimestamp(System.currentTimeMillis());
        result.setMsg("操作成功");
        result.setCode(CODE_SUCCESS);
        return result;
    }

    public static OpenApiResult fail(int code) {
        OpenApiResult result = new OpenApiResult();
        result.setTimestamp(System.currentTimeMillis());
        result.setCode(code);
        result.setMsg("操作失败");
        if (CODE_MSG_MAP.containsKey(code)) {
            result.setMsg(CODE_MSG_MAP.get(code));
        }
        return result;
    }

    public static OpenApiResult fail(String msg) {
        OpenApiResult result = new OpenApiResult();
        result.setTimestamp(System.currentTimeMillis());
        result.setMsg(msg);
        result.setCode(CODE_FAIL_BUSINESS_ERROR);
        return result;
    }

    @Override
    public String toString(){
        return JSONObject.toJSONString(this);
    }

    public static final int CODE_SUCCESS = 2000;
    public static final int CODE_FAIL = 5000;
    public static final int CODE_FAIL_DECODE_ERROR = 4001;
    public static final int CODE_FAIL_PARAM_MISSING = 4002;
    public static final int CODE_FAIL_REQUEST_EXPIRED = 4003;
    public static final int CODE_FAIL_NONCE_EXPIRED = 4004;
    public static final int CODE_FAIL_SIGN_ERROR = 4005;
    public static final int CODE_FAIL_APPID_NOT_EXIST = 4006;
    public static final int CODE_FAIL_PARAM_ERROR = 4007;
    public static final int CODE_FAIL_BUSINESS_ERROR = 4100;

    private static final Map<Integer, String> CODE_MSG_MAP;

    static {
        CODE_MSG_MAP = new HashMap<>();
        CODE_MSG_MAP.put(CODE_FAIL, "操作失败");
        CODE_MSG_MAP.put(CODE_FAIL_PARAM_MISSING, "缺少必要参数");
        CODE_MSG_MAP.put(CODE_FAIL_REQUEST_EXPIRED, "请求已过期");
        CODE_MSG_MAP.put(CODE_FAIL_NONCE_EXPIRED, "nonce已被使用");
        CODE_MSG_MAP.put(CODE_FAIL_DECODE_ERROR, "请求解密异常");
        CODE_MSG_MAP.put(CODE_FAIL_SIGN_ERROR, "签名错误");
        CODE_MSG_MAP.put(CODE_FAIL_PARAM_ERROR, "业务参数异常");
        CODE_MSG_MAP.put(CODE_FAIL_APPID_NOT_EXIST, "渠道号不存在");
    }

}
