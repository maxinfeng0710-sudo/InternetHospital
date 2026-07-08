package com.zeroy.huamei.hospital.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDeliveryConfigDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDeliveryArea;

import java.util.List;

public interface IPharmacyDeliveryAreaService extends IService<PharmacyDeliveryArea> {
    List<PharmacyDeliveryArea> listByConfigId(Integer configId);

    void add(PharmacyDeliveryConfigDTO dto);
}
