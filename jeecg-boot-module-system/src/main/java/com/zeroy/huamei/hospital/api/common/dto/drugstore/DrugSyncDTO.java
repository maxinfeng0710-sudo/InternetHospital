package com.zeroy.huamei.hospital.api.common.dto.drugstore;

import com.alibaba.fastjson.JSON;
import lombok.Data;

@Data
public class DrugSyncDTO {
    private String code;
    private Integer type;
    private Long updateTime;

    public static int TYPE_UPDATE = 1;
    public static int TYPE_ON_SHELF = 2;
    public static int TYPE_OFF_SHELF = 3;

    @Override
    public String toString(){
        return JSON.toJSONString(this);
    }
}
