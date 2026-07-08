package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp;

import lombok.Data;
import org.apache.commons.lang.RandomStringUtils;

import java.io.Serializable;

/**
 * @author qyw
 */
@Data
public class ApiJDResult implements Serializable {
    private Integer code;
    private String msg;
    private String traceId;
    private ApiJDDiagResult data;

    public static ApiJDResult success(String url,String diagId){
        ApiJDResult result = new ApiJDResult();
        result.code = CodeEnum.SUCCESS.getCode();
        result.msg = CodeEnum.SUCCESS.getMessage();
        String randomString = RandomStringUtils.random(32, "abcdefghijklmnopqrstuvwxyz0123456789");
        result.traceId = randomString;
        ApiJDDiagResult apiJDDiagResult = new ApiJDDiagResult();
        apiJDDiagResult.setDiagUrl(url);
        apiJDDiagResult.setDiagId(diagId);
        result.setData(apiJDDiagResult);
        return result;
    }

    public static ApiJDResult success(String randomString){
        ApiJDResult result = new ApiJDResult();
        result.code = CodeEnum.SUCCESS.getCode();
        result.msg = CodeEnum.SUCCESS.getMessage();
        result.traceId = randomString;
        ApiJDDiagResult apiJDDiagResult = new ApiJDDiagResult();
        result.setData(apiJDDiagResult);
        return result;
    }

    public static ApiJDResult fail(){
        ApiJDResult result = new ApiJDResult();
        result.code = CodeEnum.FAIL.getCode();
        result.msg = CodeEnum.FAIL.getMessage();
        String randomString = RandomStringUtils.random(32, "abcdefghijklmnopqrstuvwxyz0123456789");
        result.traceId = randomString;
        return result;
    }

    public static ApiJDResult fail(CodeEnum codeEnum){
        ApiJDResult result = new ApiJDResult();
        result.code = codeEnum.getCode();
        result.msg = codeEnum.getMessage();
        String randomString = RandomStringUtils.random(32, "abcdefghijklmnopqrstuvwxyz0123456789");
        result.traceId = randomString;
        return result;
    }

    public static ApiJDResult fail(CodeEnum codeEnum, String customMsg) {
        ApiJDResult result = new ApiJDResult();
        result.code = codeEnum.getCode();
        result.msg = customMsg != null ? customMsg : codeEnum.getMessage();
        String randomString = RandomStringUtils.random(32, "abcdefghijklmnopqrstuvwxyz0123456789");
        result.traceId = randomString;
        return result;
    }

    public enum CodeEnum {
        /**
         * code枚举
         */
        SUCCESS(0, "成功"),
        FAIL(4000, "处理失败"),
        SIGN_ERROR(4002, "校验签名失败"),
        FAMILYFILES_ERROR(4003, "请填写监护人信息"),
        SHIMING_ERROR(4004, "实名认证失败"),
        YANQIAN_ERROR(4005, "验签失败"),
        WZ_ERROR(4006,"已有在途问诊"),
        CAOZUOPINFAN_ERROR(4007, "操作频繁请稍后再试"),
        ;

        private final int code;
        private final String message;
        CodeEnum(int code, String message) {
            this.code = code;
            this.message = message;
        }
        public int getCode() {
            return code;
        }
        public String getMessage() {
            return message;
        }
    }
}
