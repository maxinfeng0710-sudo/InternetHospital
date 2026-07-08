package com.zeroy.huamei.hospital.api.yifeng.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

//商品上下架同步
@Data
public class UpAndDownShelvesDTO extends BaseDTO {

    //渠道标识
    private String source;

    //药房ID
    private String pharmacyId;

    //药品ID
    private String medicineId;

    //状态：1、上架 2、下架
    private String state;

}
