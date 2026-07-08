package com.zeroy.huamei.hospital.thirdParty.weibao.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoPrescription;
import com.zeroy.huamei.hospital.thirdParty.weibao.mapper.WeibaoPrescriptionMapper;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoPrescriptionService;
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
public class WeibaoPrescriptionServiceImpl extends ServiceImpl<WeibaoPrescriptionMapper, WeibaoPrescription> implements IWeibaoPrescriptionService {

}
