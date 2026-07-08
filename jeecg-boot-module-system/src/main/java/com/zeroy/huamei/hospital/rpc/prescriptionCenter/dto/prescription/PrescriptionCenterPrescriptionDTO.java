package com.zeroy.huamei.hospital.rpc.prescriptionCenter.dto.prescription;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.annotation.JSONField;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@Data
public class PrescriptionCenterPrescriptionDTO {
    // 处⽅号
    @JSONField(name = "Id")
    private String Id;
    // 开⽅时间
    @JSONField(name = "PresTime")
    private String PresTime;
    // 药品信息列表
    @JSONField(name = "Items")
    private List<PrescriptionCenterItemDTO> Items;

    public PrescriptionCenterPrescriptionDTO(){}

    public PrescriptionCenterPrescriptionDTO(Prescription prescription, List<WesternPrescriptionItemVO> items){
        this.Id = prescription.getId().toString();
        this.PresTime = DateUtil.formatDateTime(prescription.getCreateTime());
        this.Items = items.stream().map(PrescriptionCenterItemDTO::new).collect(Collectors.toList());
    }

}
