package com.zeroy.huamei.hospital.pharmacy.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.mapper.PharmacyMapper;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyDecoctingAmountService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: 药房管理
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
public class PharmacyServiceImpl extends ServiceImpl<PharmacyMapper, Pharmacy> implements IPharmacyService {

    private final IPharmacyDecoctingAmountService pharmacyDecoctingAmountService;
    private final IPharmacyMenuService pharmacyMenuService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePharmacy(Pharmacy pharmacy) throws Exception {
        this.save(pharmacy);

        PharmacyMenu menu = new PharmacyMenu(pharmacy);
        pharmacyMenuService.add(menu);

        pharmacyDecoctingAmountService.saveDecoctingAmount(pharmacy);
    }

    @Override
    public Pharmacy getQianbs() {
        return this.getOne(
                new LambdaQueryWrapper<Pharmacy>()
                        .eq(Pharmacy::getSource, CodexBase.SOURCE_QIANBS)
                        .eq(Pharmacy::getIsEnabled, true),
                false
        );
    }

    @Override
    public Pharmacy getBySource(Integer medicalSource) {
        return this.getOne(
                new LambdaQueryWrapper<Pharmacy>()
                        .eq(Pharmacy::getSource, medicalSource)
                        .eq(Pharmacy::getIsEnabled, true),
                false
        );
    }

    @Override
    public void updatePharmacy(Pharmacy pharmacy) throws Exception {
        this.updateById(pharmacy);
        pharmacyDecoctingAmountService.saveDecoctingAmount(pharmacy);
    }

    @Override
    public Pharmacy getWeibao() {
        return this.getOne(
                new LambdaQueryWrapper<Pharmacy>()
                        .eq(Pharmacy::getSource, CodexBase.SOURCE_WEIBAO)
                        .eq(Pharmacy::getIsEnabled, true),
                false
        );
    }

    @Override
    public Pharmacy geYf() {
        return this.getOne(
                new LambdaQueryWrapper<Pharmacy>()
                        .eq(Pharmacy::getSource, CodexBase.SOURCE_YF)
                        .eq(Pharmacy::getIsEnabled, true),
                false
        );
    }

    @Override
    public Pharmacy geYaoFangWang() {
        return this.getOne(
                new LambdaQueryWrapper<Pharmacy>()
                        .eq(Pharmacy::getSource, CodexBase.SOURCE_YAOFANGWANG)
                        .eq(Pharmacy::getIsEnabled, true),
                false
        );
    }

    @Override
    public Pharmacy getDingDang() {
        return this.getOne(
                new LambdaQueryWrapper<Pharmacy>()
                        .eq(Pharmacy::getSource, CodexBase.SOURCE_DINGDANG)
                        .eq(Pharmacy::getIsEnabled, true),
                false
        );
    }
}
