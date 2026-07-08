package com.zeroy.huamei.hospital.api.dingdang.result;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 接口统一返回格式
 */
@Data
@AllArgsConstructor
public class ApiResult {
    private Integer code;
    private String msg;

    public static ApiResult success() {
        return new ApiResult(0, "success");
    }

    public static ApiResult fail(String msg) {
        return new ApiResult(-1, msg);
    }
}
