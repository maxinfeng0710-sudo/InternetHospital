package com.zeroy.huamei.hospital.prescription.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.mapper.WesternPrescriptionItemMapper;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 西药处方明细
 * @Author: lty
 * @Date: 2023-03-13
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
public class WesternPrescriptionItemServiceImpl extends ServiceImpl<WesternPrescriptionItemMapper, WesternPrescriptionItem> implements IWesternPrescriptionItemService {

    @Override
    public List<WesternPrescriptionItemVO> getByPrescriptionId(Long prescriptionId) {
        return this.getBaseMapper().getByPrescriptionId(prescriptionId);
    }

    @Override
    public List<WesternPrescriptionItemVO> getByInterrogationId(Long interrogationId) {
        return this.getBaseMapper().getByInterrogationId(interrogationId);
    }

    @Override
    public List<WesternPrescriptionItemVO> getByInterrogationIdJD(Long interrogationId) {
        return this.getBaseMapper().getByInterrogationIdJD(interrogationId);
    }

    @Override
    public List<WesternPrescriptionItem> listByPrescriptionId(Long prescriptionId) {
        return this.list(new LambdaQueryWrapper<WesternPrescriptionItem>().eq(WesternPrescriptionItem::getPrescriptionId, prescriptionId));
    }

    @Override
    public List<WesternPrescriptionItem> listByInterrogationId(Long interrogationId) {
        return this.list(new LambdaQueryWrapper<WesternPrescriptionItem>().eq(WesternPrescriptionItem::getInterrogationId, interrogationId).isNull(WesternPrescriptionItem::getPrescriptionId));
    }

    @Override
    public List<WesternPrescriptionItem> listByInterrogationJDId(Long interrogationId) {
        return this.list(new LambdaQueryWrapper<WesternPrescriptionItem>().eq(WesternPrescriptionItem::getInterrogationId, interrogationId));
    }

    @Override
    public List<WesternPrescriptionItemVO> getByPrescriptionsId(List<Long> prescriptionId) {
        return this.getBaseMapper().getByPrescriptionIdList(prescriptionId);
    }
}
