package com.zeroy.huamei.hospital.api.prescriptionCenter.dto;

import cn.hutool.core.date.DateUtil;
import lombok.Data;

import java.io.Serializable;

/**
 * @author lty
 */
@Data
public class PrescriptionCenterApiResult implements Serializable {
    private Integer Code;
    private String Msg;
    private String Data;
    private String Timestamp;

    public static PrescriptionCenterApiResult success(){
        PrescriptionCenterApiResult result = new PrescriptionCenterApiResult();
        result.Code = CodeEnum.SUCCESS.getCode();
        result.Msg = CodeEnum.SUCCESS.getMessage();
        result.Timestamp = DateUtil.now();
        return result;
    }

    public static PrescriptionCenterApiResult success(String data){
        PrescriptionCenterApiResult result = new PrescriptionCenterApiResult();
        result.Code = CodeEnum.SUCCESS.getCode();
        result.Msg = CodeEnum.SUCCESS.getMessage();
        result.Data = data;
        result.Timestamp = DateUtil.now();
        return result;
    }

    public static PrescriptionCenterApiResult fail(){
        PrescriptionCenterApiResult result = new PrescriptionCenterApiResult();
        result.Code = CodeEnum.FAIL.getCode();
        result.Msg = CodeEnum.FAIL.getMessage();
        result.Timestamp = DateUtil.now();
        return result;
    }

    public static PrescriptionCenterApiResult fail(CodeEnum codeEnum){
        PrescriptionCenterApiResult result = new PrescriptionCenterApiResult();
        result.Code = codeEnum.getCode();
        result.Msg = codeEnum.getMessage();
        result.Timestamp = DateUtil.now();
        return result;
    }

    public enum CodeEnum {
        /**
         * code枚举
         */
        SUCCESS(0, "成功"),
        FAIL(4000, "失败"),
        SIGN_ERROR(4001, "签名错误"),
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
