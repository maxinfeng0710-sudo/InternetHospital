package com.zeroy.huamei.hospital.prescription.vo;

import cn.hutool.core.io.FileUtil;
import com.zeroy.huamei.hospital.doctor.dto.ChinesePrescriptionDTO;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import lombok.Data;

/**
 * @author lty
 */
@Data
public class ChinesePrescriptionWithItemsVO extends PrescriptionWithItemsVO{

    private ChinesePrescriptionDTO instruction;

    public ChinesePrescriptionWithItemsVO(){}

    public ChinesePrescriptionWithItemsVO(ChinesePrescriptionDTO dto, Prescription p){
        this.instruction = dto;
        super.setSource(p.getMedicalSource());
        super.setId(p.getId());
        super.setTotalPrice(p.getTotalPrice());
        if (!p.getPdfPath().contains("https:")){
            super.setPdfPath(FileUtil.getName(p.getPdfPath()));
        }else {
            super.setPdfPath(p.getPdfPath());
        }
        super.setDeliveryType(2);
    }
}
