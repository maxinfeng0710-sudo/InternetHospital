package com.zeroy.huamei.hospital.api.yifeng.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

//推送发票消息
@Data
public class InvoiceMessageDTO extends BaseDTO {

    //渠道标识
    private String source;

    //益丰 - 三方返回订单编号
    private String thirdPartyId;

    //发票地址
    private String invoiceUrl;

}
