package com.zeroy.huamei.hospital.codex.req;

import lombok.Data;

@Data
public class CodexBaseReq {

    /**
     * 商品通用名
     */
    private String generalName;

    /**
     * 来源：11-九州通；99-其它
     */
    private Integer source;
}
