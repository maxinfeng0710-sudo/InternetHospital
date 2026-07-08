package com.zeroy.huamei.hospital.codex.req;

import com.zeroy.huamei.common.BaseQuery;
import lombok.Data;

import java.io.Serializable;

@Data
public class CodexQueryReq extends BaseQuery implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 商品通用名
     */
    private String generalName;
    /**
     * 商品名
     */
    private String chineseName;
    /**
     * 生产厂家
     */
    private String productArea;

    // 是否处方药
    private Boolean isPrescription;
}
