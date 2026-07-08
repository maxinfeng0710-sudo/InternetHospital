package com.zeroy.huamei.hospital.pharmacy.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDeliveryConfigDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDeliveryArea;
import com.zeroy.huamei.hospital.pharmacy.mapper.PharmacyDeliveryAreaMapper;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyDeliveryAreaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class PharmacyDeliveryAreaServiceImpl extends ServiceImpl<PharmacyDeliveryAreaMapper, PharmacyDeliveryArea> implements IPharmacyDeliveryAreaService {

    @Override
    public List<PharmacyDeliveryArea> listByConfigId(Integer configId) {
        return this.list(
                new LambdaQueryWrapper<PharmacyDeliveryArea>()
                        .eq(PharmacyDeliveryArea::getPharmacyDeliveryConfigId, configId)
        );
    }

    @Override
    public void add(PharmacyDeliveryConfigDTO dto) {
        List<PharmacyDeliveryArea> list = new ArrayList<>();
        for (List<String> strings : dto.getArea()) {
            PharmacyDeliveryArea area = new PharmacyDeliveryArea();
            area.setPharmacyDeliveryConfigId(dto.getId());
            if (strings.size() > 0) {
                area.setProvince(strings.get(0));
            }
            if (strings.size() > 1) {
                area.setCity(strings.get(1));
            }
            list.add(area);
        }
        this.saveBatch(list);
    }

}
