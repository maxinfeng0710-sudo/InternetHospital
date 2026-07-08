package com.zeroy.huamei.hospital.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDeliveryConfigDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDeliveryConfig;
import com.zeroy.huamei.hospital.pharmacy.vo.PharmacyDeliveryConfigVO;

public interface IPharmacyDeliveryConfigService extends IService<PharmacyDeliveryConfig> {
    PharmacyDeliveryConfigVO getByPharmacyId(Long pharmacyId);

    void edit(PharmacyDeliveryConfigDTO dto);
}
