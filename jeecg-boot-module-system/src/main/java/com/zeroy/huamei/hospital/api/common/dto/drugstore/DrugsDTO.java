package com.zeroy.huamei.hospital.api.common.dto.drugstore;

import com.alibaba.fastjson.JSON;
import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

import java.util.List;

@Data
public class DrugsDTO extends BaseDTO {
    private List<DrugSyncDTO> drugs;

    @Override
    public String toString(){
        return JSON.toJSONString(this);
    }
}
