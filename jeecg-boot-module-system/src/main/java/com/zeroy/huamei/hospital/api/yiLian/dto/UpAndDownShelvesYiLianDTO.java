package com.zeroy.huamei.hospital.api.yiLian.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

//商品上下架同步
@Data
public class UpAndDownShelvesYiLianDTO extends BaseDTO {

    //渠道标识
    private String source;

    //药品ID
    private String drugNo;

    //状态：1、上架 0、下架
    private Boolean state;

}
