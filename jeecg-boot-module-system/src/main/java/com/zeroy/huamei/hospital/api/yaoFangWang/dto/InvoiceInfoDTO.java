package com.zeroy.huamei.hospital.api.yaoFangWang.dto;

import lombok.Data;

/**
 * 发票信息子实体
 */
@Data
public class InvoiceInfoDTO {
    /**
     * 0=不需要发票,1=需要发票
     */
    private String invoice_type;
    /**
     * 发票抬头(当invoice_type=1时必填)
     */
    private String invoice_name;
}
