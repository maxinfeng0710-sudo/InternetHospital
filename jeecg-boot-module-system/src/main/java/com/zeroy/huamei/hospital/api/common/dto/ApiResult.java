package com.zeroy.huamei.hospital.api.common.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author lty
 */
@Data
public class ApiResult implements Serializable {
    private Integer code;
    private String message;

    public static ApiResult success(){
        ApiResult result = new ApiResult();
        result.code = CodeEnum.SUCCESS.getCode();
        result.message = CodeEnum.SUCCESS.getMessage();
        return result;
    }

    public static ApiResult fail(){
        ApiResult result = new ApiResult();
        result.code = CodeEnum.FAIL.getCode();
        result.message = CodeEnum.FAIL.getMessage();
        return result;
    }

    public static ApiResult fail(CodeEnum codeEnum){
        ApiResult result = new ApiResult();
        result.code = codeEnum.getCode();
        result.message = codeEnum.getMessage();
        return result;
    }

    public enum CodeEnum {
        /**
         * code枚举
         */
        SUCCESS(200, "处理成功"),
        FAIL(4000, "处理失败"),
        SIGN_ERROR(4002, "校验签名失败"),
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
