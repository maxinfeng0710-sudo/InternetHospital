package com.zeroy.huamei.hospital.thirdParty.nuanwa.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.entity.NuanWaReimbursement;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.mapper.NuanWaReimbursementMapper;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.service.INuanWaReimbursementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class NuanWaReimbursementServiceImpl extends ServiceImpl<NuanWaReimbursementMapper, NuanWaReimbursement> implements INuanWaReimbursementService {

    @Override
    public NuanWaReimbursement getByShopOrderId(Integer shopOrderId) {
        return this.getOne(
                new LambdaQueryWrapper<NuanWaReimbursement>()
                        .eq(NuanWaReimbursement::getBizId, shopOrderId)
                        .eq(NuanWaReimbursement::getType, NuanWaReimbursement.TYPE_SHOP)
        );
    }

    @Override
    public NuanWaReimbursement getByPrescriptionId(Long id) {
        return this.getOne(
                new LambdaQueryWrapper<NuanWaReimbursement>()
                        .eq(NuanWaReimbursement::getBizId, id)
                        .eq(NuanWaReimbursement::getType, NuanWaReimbursement.TYPE_QUOTE)
        );
    }
}
