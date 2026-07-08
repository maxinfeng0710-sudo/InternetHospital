package com.zeroy.huamei.hospital.rpc.jingDong.dto;

import com.zeroy.huamei.hospital.rpc.jingDong.dto.common.BaseDTO;
import lombok.Data;

@Data
public class PreCheckDTO extends BaseDTO {


    /**
     * 物流类型 typeLogistics
     * 1、ed-m-0001	特惠送
     * 2、ed-m-0001	特惠送
     */
    public PreCheckDTO(String typeLogistics){
        super(typeLogistics);
    }
}
