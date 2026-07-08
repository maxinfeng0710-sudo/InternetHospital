package com.zeroy.huamei.hospital.thirdParty.nuanwa.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.entity.NuanWaReimbursement;

/**
 * @author lty
 */
public interface INuanWaReimbursementService extends IService<NuanWaReimbursement> {
    NuanWaReimbursement getByShopOrderId(Integer id);

    NuanWaReimbursement getByPrescriptionId(Long id);
}
