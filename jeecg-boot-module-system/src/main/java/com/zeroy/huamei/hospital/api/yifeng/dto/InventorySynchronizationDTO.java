package com.zeroy.huamei.hospital.api.yifeng.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

//商品库存同步接口对接
@Data
public class InventorySynchronizationDTO extends BaseDTO {

    //渠道标识
    private String source;

    //药房ID
    private String pharmacyId;

    //药品ID
    private String medicineId;

    //库存
    private String inventory;

}
