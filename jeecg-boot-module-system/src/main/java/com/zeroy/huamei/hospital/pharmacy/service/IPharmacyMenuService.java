package com.zeroy.huamei.hospital.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;

import java.util.List;

/**
 * @Description: 药房目录
 * @Author: lty
 * @Date: 2024-01-03
 */
public interface IPharmacyMenuService extends IService<PharmacyMenu> {

    void edit(PharmacyMenu menu);

    int countByPharmacyId(Long pharmacyId);

    void add(PharmacyMenu menu);

    PharmacyMenu getDefaultByPharmacy(Long id);

    PharmacyMenu getByConfigAndPharmacyId(PharmacyChannelConfig config, Long pharmacyId);

    List<PharmacyMenu> getAllDefault();

    List<PharmacyMenu> listByPharmacyId(Long pharmacyId);
}
