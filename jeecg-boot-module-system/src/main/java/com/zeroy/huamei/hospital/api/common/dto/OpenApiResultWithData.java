package com.zeroy.huamei.hospital.api.common.dto;

import lombok.Data;

@Data
public class OpenApiResultWithData<T> extends OpenApiResult {

    private T data;

    public static <T> OpenApiResultWithData<T> success(T data) {
        OpenApiResultWithData<T> result = new OpenApiResultWithData<>();
        result.setTimestamp(System.currentTimeMillis());
        result.setMsg("操作成功");
        result.setCode(CODE_SUCCESS);
        result.setData(data);
        return result;
    }

}
