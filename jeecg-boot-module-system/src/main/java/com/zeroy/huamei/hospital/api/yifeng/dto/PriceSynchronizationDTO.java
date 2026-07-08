package com.zeroy.huamei.hospital.api.yifeng.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

//商品价格同步
@Data
public class PriceSynchronizationDTO extends BaseDTO {

    //渠道标识
    private String source;

    //药房ID
    private String pharmacyId;

    //药品ID
    private String medicineId;

    //价格
    private String price;

}
