package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp;

import lombok.Data;
import org.apache.commons.lang.RandomStringUtils;

import java.io.Serializable;

/**
 * @author qyw
 */
@Data
public class ApiJDXiangQingResult implements Serializable {
    private Integer code;
    private String msg;
    private String traceId;
    private ConsultationDetailsResult data;

    public static ApiJDXiangQingResult success(ConsultationDetailsResult consultationDetailsResult){
        ApiJDXiangQingResult result = new ApiJDXiangQingResult();
        result.code = CodeEnum.SUCCESS.getCode();
        result.msg = CodeEnum.SUCCESS.getMessage();
        String randomString = RandomStringUtils.random(32, "abcdefghijklmnopqrstuvwxyz0123456789");
        result.traceId = randomString;
        result.data = consultationDetailsResult;
        return result;
    }

    public static ApiJDXiangQingResult fail(ApiJDXiangQingResult.CodeEnum codeEnum){
        ApiJDXiangQingResult result = new ApiJDXiangQingResult();
        result.code = codeEnum.getCode();
        result.msg = codeEnum.getMessage();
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
