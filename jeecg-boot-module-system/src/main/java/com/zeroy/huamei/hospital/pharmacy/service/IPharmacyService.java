package com.zeroy.huamei.hospital.pharmacy.service;

import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 药房管理
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
public interface IPharmacyService extends IService<Pharmacy> {

    void savePharmacy(Pharmacy pharmacy) throws Exception;

    Pharmacy getQianbs();

    Pharmacy getBySource(Integer medicalSource);

    void updatePharmacy(Pharmacy pharmacy) throws Exception;

    Pharmacy getWeibao();

    Pharmacy geYf();

    Pharmacy geYaoFangWang();

    Pharmacy getDingDang();
}
