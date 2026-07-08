package com.zeroy.huamei.hospital.thirdParty.weibao.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoPrescriptionSku;
import com.zeroy.huamei.hospital.thirdParty.weibao.mapper.WeibaoPrescriptionSkuMapper;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoPrescriptionSkuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class WeibaoPrescriptionSkuServiceImpl extends ServiceImpl<WeibaoPrescriptionSkuMapper, WeibaoPrescriptionSku> implements IWeibaoPrescriptionSkuService {

}
