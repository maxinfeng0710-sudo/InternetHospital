package com.zeroy.huamei.hospital.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyChannelConfigDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;

/**
 * @Description: 药房目录分渠道配置
 * @Author: lty
 * @Date: 2024-01-03
 */
public interface IPharmacyChannelConfigService extends IService<PharmacyChannelConfig> {

    PharmacyChannelConfig getByChannel(String channel);

    void edit(PharmacyChannelConfigDTO dto);

    Boolean getByChannelBoolean(String channel);
}
