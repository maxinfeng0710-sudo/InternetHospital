package com.zeroy.huamei.hospital.rpc.shangHaiCA.dto;

import lombok.Data;

@Data
public class SealSignParamDTO {
    private String api_key;
    private String api_secret;
    private SealDTO seal;
    public SealSignParamDTO(String content){
        this.seal = new SealDTO();
        this.seal.getKeyword().setPage(1);
        this.seal.getKeyword().setX(35000);
        this.seal.getKeyword().setContent(content);
        this.seal.getSize().setWidth(40);
        this.seal.getSize().setHeight(40);
    }

    public SealSignParamDTO(String content, String type) {
        this.seal = new SealDTO();
        this.seal.getKeyword().setPage(1);
        this.seal.getKeyword().setX(18000);
        this.seal.getKeyword().setY(-5000);
        this.seal.getKeyword().setContent(content);
        this.seal.getSize().setWidth(40);
        this.seal.getSize().setHeight(40);
    }

}
