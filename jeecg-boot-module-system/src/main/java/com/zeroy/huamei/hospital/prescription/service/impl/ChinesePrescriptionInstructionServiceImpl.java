package com.zeroy.huamei.hospital.prescription.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionInstruction;
import com.zeroy.huamei.hospital.prescription.mapper.ChinesePrescriptionInstructionMapper;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionInstructionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class ChinesePrescriptionInstructionServiceImpl extends ServiceImpl<ChinesePrescriptionInstructionMapper, ChinesePrescriptionInstruction> implements IChinesePrescriptionInstructionService {

    @Override
    public void removeByPrescriptionId(Long prescriptionId) {
        this.remove(
                new LambdaQueryWrapper<ChinesePrescriptionInstruction>()
                        .eq(ChinesePrescriptionInstruction::getPrescriptionId, prescriptionId)
        );
    }

    @Override
    public ChinesePrescriptionInstruction getByPrescriptionId(Long prescriptionId) {
        return this.getOne(
                new LambdaQueryWrapper<ChinesePrescriptionInstruction>()
                        .eq(ChinesePrescriptionInstruction::getPrescriptionId, prescriptionId)
        );
    }
}
