package com.zeroy.huamei.hospital.api.weiBao.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

import java.util.List;

@Data
public class StandardProductDTO extends BaseDTO {
    // 更新的药品id
    private List<String> update;
    // 新增的药品id
    private List<String> add;
    // 删除的药品id
    private List<String> remove;
}
