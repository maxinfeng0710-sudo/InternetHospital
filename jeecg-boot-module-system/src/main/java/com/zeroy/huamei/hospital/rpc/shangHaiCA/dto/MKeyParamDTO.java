package com.zeroy.huamei.hospital.rpc.shangHaiCA.dto;

import lombok.Data;

@Data
public class MKeyParamDTO {
    private String api_key;
    private String api_secret;
    private SealDTO seal;
    public MKeyParamDTO(){
        this.seal = new SealDTO();
        this.seal.getKeyword().setPage(0);
        this.seal.getKeyword().setX(10000);
        this.seal.getKeyword().setY(500);
        this.seal.getSize().setWidth(24);
        this.seal.getSize().setHeight(8);
        this.seal.setAlpha(10);
    }
}
