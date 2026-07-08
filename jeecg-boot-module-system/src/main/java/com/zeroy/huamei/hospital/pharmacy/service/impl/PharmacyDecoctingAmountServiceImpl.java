package com.zeroy.huamei.hospital.pharmacy.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDecoctingAmountDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDecoctingAmount;
import com.zeroy.huamei.hospital.pharmacy.mapper.PharmacyDecoctingAmountMapper;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyDecoctingAmountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@DS("hmService")
public class PharmacyDecoctingAmountServiceImpl extends ServiceImpl<PharmacyDecoctingAmountMapper, PharmacyDecoctingAmount> implements IPharmacyDecoctingAmountService {

    @Override
    public void fill(List<Pharmacy> records) {
        for (Pharmacy record : records) {
            this.fill(record);
        }
    }

    @Override
    public List<PharmacyDecoctingAmount> getByPharmacyId(Long id) {
        return this.list(
                new LambdaQueryWrapper<PharmacyDecoctingAmount>()
                        .eq(PharmacyDecoctingAmount::getPharmacyId, id)
        );
    }

    @Override
    public void saveDecoctingAmount(Pharmacy pharmacy) throws Exception {
        Integer drugDosageCount = 0;
        Set<String> drugDosages = new HashSet<>();
        for (PharmacyDecoctingAmountDTO pharmacyDecoctingAmountDTO : pharmacy.getDecoctingAmount()) {
            drugDosageCount += pharmacyDecoctingAmountDTO.getDrugDosage().length;
            drugDosages.addAll(Arrays.asList(pharmacyDecoctingAmountDTO.getDrugDosage()));
        }
        if (drugDosageCount > drugDosages.size()) {
            throw new Exception("剂型配置冲突！");
        }
        this.remove(
                new LambdaQueryWrapper<PharmacyDecoctingAmount>()
                        .eq(PharmacyDecoctingAmount::getPharmacyId, pharmacy.getId())
        );
        List<PharmacyDecoctingAmount> list = pharmacy.getDecoctingAmount().stream().map(
                PharmacyDecoctingAmount::new
        ).collect(Collectors.toList());
        for (PharmacyDecoctingAmount pharmacyDecoctingAmount : list) {
            pharmacyDecoctingAmount.setPharmacyId(pharmacy.getId());
        }
        this.saveBatch(list);
    }

    @Override
    public void removeByPharmacyId(String id) {
        this.remove(
                new LambdaQueryWrapper<PharmacyDecoctingAmount>()
                        .eq(PharmacyDecoctingAmount::getPharmacyId, id)
        );
    }

    @Override
    public void removeByPharmacyIds(List<String> ids) {
        this.remove(
                new LambdaQueryWrapper<PharmacyDecoctingAmount>()
                        .in(PharmacyDecoctingAmount::getPharmacyId, ids)
        );
    }

    @Override
    public void fill(Pharmacy pharmacy) {
        List<PharmacyDecoctingAmount> list = this.getByPharmacyId(pharmacy.getId());
        pharmacy.setDecoctingAmount(list.stream().map(PharmacyDecoctingAmountDTO::new).collect(Collectors.toList()));
    }
}
