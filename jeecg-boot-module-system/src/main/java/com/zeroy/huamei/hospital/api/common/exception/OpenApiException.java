package com.zeroy.huamei.hospital.api.common.exception;

import lombok.Data;

@Data
public class OpenApiException extends Exception{
    private int code;

    public OpenApiException(int code){
        super();
        this.code = code;
    }



}
