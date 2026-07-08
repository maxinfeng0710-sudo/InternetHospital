package com.zeroy.huamei.hospital.pharmacy.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyChannelConfigDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.mapper.PharmacyChannelConfigMapper;
import com.zeroy.huamei.hospital.pharmacy.mapper.PharmacyMenuMapper;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class PharmacyChannelConfigServiceImpl extends ServiceImpl<PharmacyChannelConfigMapper, PharmacyChannelConfig> implements IPharmacyChannelConfigService {

    private final PharmacyMenuMapper pharmacyMenuMapper;

    @Override
    public PharmacyChannelConfig getByChannel(String channel) {
        return this.getOne(
                new LambdaQueryWrapper<PharmacyChannelConfig>()
                        .eq(PharmacyChannelConfig::getChannel, channel)
        );
    }

    @Override
    public Boolean getByChannelBoolean(String channel) {
        PharmacyChannelConfig pharmacyChannelConfig = this.getOne(
                new LambdaQueryWrapper<PharmacyChannelConfig>()
                        .eq(PharmacyChannelConfig::getChannel, channel)
        );
        if(pharmacyChannelConfig == null){
            return  false;
        } else {
            return pharmacyChannelConfig.getIsInsurance();
        }
    }

    @Override
    public void edit(PharmacyChannelConfigDTO dto) {
        if (dto.getMenuIds() != null) {
            Set<Long> pharmacies = new HashSet<>();
            List<Integer> menuIdNew = new ArrayList<>();
            for (Integer menuId : dto.getMenuIds()) {
                PharmacyMenu pharmacyMenu = pharmacyMenuMapper.selectById(menuId);
                if(pharmacyMenu != null) {
                    pharmacies.add(pharmacyMenu.getPharmacyId());
                    menuIdNew.add(menuId);
                }
            }
            if (pharmacies.size() != dto.getMenuIds().size()) {
                throw new ValidateException("不可同时配置同一药店下多个目录");
            }
            dto.setMenuIds(menuIdNew);
        }
        PharmacyChannelConfig config = new PharmacyChannelConfig(dto);
        this.remove(new LambdaQueryWrapper<PharmacyChannelConfig>().eq(PharmacyChannelConfig::getChannel, config.getChannel()));
        this.save(config);
    }
}
