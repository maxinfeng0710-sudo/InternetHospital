package com.zeroy.huamei.hospital.pharmacy.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDeliveryConfigDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDeliveryArea;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDeliveryConfig;
import com.zeroy.huamei.hospital.pharmacy.mapper.PharmacyDeliveryConfigMapper;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyDeliveryAreaService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyDeliveryConfigService;
import com.zeroy.huamei.hospital.pharmacy.vo.PharmacyDeliveryConfigVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class PharmacyDeliveryConfigServiceImpl extends ServiceImpl<PharmacyDeliveryConfigMapper, PharmacyDeliveryConfig> implements IPharmacyDeliveryConfigService {

    private final IPharmacyDeliveryAreaService pharmacyDeliveryAreaService;

    @Override
    public PharmacyDeliveryConfigVO getByPharmacyId(Long pharmacyId) {
        PharmacyDeliveryConfig pharmacyDeliveryConfig = this.getOne(
                new LambdaQueryWrapper<PharmacyDeliveryConfig>()
                        .eq(PharmacyDeliveryConfig::getPharmacyId, pharmacyId)
        );
        if (pharmacyDeliveryConfig == null) {
            pharmacyDeliveryConfig = new PharmacyDeliveryConfig(pharmacyId);
            this.save(pharmacyDeliveryConfig);
        }
        PharmacyDeliveryConfigVO vo = new PharmacyDeliveryConfigVO(pharmacyDeliveryConfig);
        List<PharmacyDeliveryArea> pharmacyDeliveryAreas = pharmacyDeliveryAreaService.listByConfigId(pharmacyDeliveryConfig.getId());
        for (PharmacyDeliveryArea pharmacyDeliveryArea : pharmacyDeliveryAreas) {
            List<String> area = new ArrayList<>();
            if (StrUtil.isNotEmpty(pharmacyDeliveryArea.getProvince())) {
                area.add(pharmacyDeliveryArea.getProvince());
            }
            if (StrUtil.isNotEmpty(pharmacyDeliveryArea.getCity())) {
                area.add(pharmacyDeliveryArea.getCity());
            }
            vo.getArea().add(area);
        }
        return vo;
    }

    @Override
    public void edit(PharmacyDeliveryConfigDTO dto) {
        PharmacyDeliveryConfig pharmacyDeliveryConfig = new PharmacyDeliveryConfig(dto);
        this.updateById(pharmacyDeliveryConfig);

        pharmacyDeliveryAreaService.remove(
                new LambdaQueryWrapper<PharmacyDeliveryArea>()
                        .eq(PharmacyDeliveryArea::getPharmacyDeliveryConfigId, dto.getId())
        );

        pharmacyDeliveryAreaService.add(dto);

    }
}
