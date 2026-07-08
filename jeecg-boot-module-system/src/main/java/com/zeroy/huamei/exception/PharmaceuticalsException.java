package com.zeroy.huamei.exception;

import lombok.Data;

@Data
public class PharmaceuticalsException extends Exception{
    private int code;
    private String msg;

    public PharmaceuticalsException(int code,String msg){
        super();
        this.code = code;
        this.msg = msg;
    }

    public PharmaceuticalsException(String msg){
        super();
        this.msg = msg;
    }



}
