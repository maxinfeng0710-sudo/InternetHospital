package com.zeroy.huamei.hospital.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDecoctingAmount;

import java.util.List;

public interface IPharmacyDecoctingAmountService extends IService<PharmacyDecoctingAmount> {

    void fill(List<Pharmacy> records);

    void fill(Pharmacy records);

    List<PharmacyDecoctingAmount> getByPharmacyId(Long id);

    void saveDecoctingAmount(Pharmacy pharmacy) throws Exception;

    void removeByPharmacyId(String id);

    void removeByPharmacyIds(List<String> asList);
}
