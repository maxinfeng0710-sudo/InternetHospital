package com.zeroy.huamei.hospital.prescription.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionInstruction;

public interface IChinesePrescriptionInstructionService extends IService<ChinesePrescriptionInstruction> {


    void removeByPrescriptionId(Long prescriptionId);

    ChinesePrescriptionInstruction getByPrescriptionId(Long prescriptionId);
}
