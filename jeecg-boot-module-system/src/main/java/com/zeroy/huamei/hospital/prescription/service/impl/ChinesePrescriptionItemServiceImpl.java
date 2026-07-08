package com.zeroy.huamei.hospital.prescription.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.mapper.ChinesePrescriptionItemMapper;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.ChinesePrescriptionItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class ChinesePrescriptionItemServiceImpl extends ServiceImpl<ChinesePrescriptionItemMapper, ChinesePrescriptionItem> implements IChinesePrescriptionItemService {

    private final ICodexBaseService codexBaseService;

    @Override
    public void removeByPrescriptionId(Long prescriptionId) {
        this.remove(
                new LambdaQueryWrapper<ChinesePrescriptionItem>()
                        .eq(ChinesePrescriptionItem::getPrescriptionId, prescriptionId)
        );
    }

    @Override
    public List<ChinesePrescriptionItem> listByPrescriptionId(Long prescriptionId) {
        return this.list(
                new LambdaQueryWrapper<ChinesePrescriptionItem>()
                        .eq(ChinesePrescriptionItem::getPrescriptionId, prescriptionId)
        );
    }

    @Override
    public List<ChinesePrescriptionItemVO> getByPrescriptionId(Long prescriptionId) {
        List<ChinesePrescriptionItem> list = this.listByPrescriptionId(prescriptionId);
        for (ChinesePrescriptionItem chinesePrescriptionItem : list) {
            chinesePrescriptionItem.setGeneralName(codexBaseService.getById(chinesePrescriptionItem.getCodexId()).getGeneralName());
        }
        return list.stream().map(ChinesePrescriptionItemVO::new).collect(Collectors.toList());
    }
}
