package com.zeroy.huamei.hospital.thirdParty.yifeng.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfExpressDetail;
import com.zeroy.huamei.hospital.thirdParty.yifeng.mapper.YfExpressDetailMapper;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.IYfExpressDetailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author qyw
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class YfExpressDetailServiceImpl extends ServiceImpl<YfExpressDetailMapper, YfExpressDetail> implements IYfExpressDetailService {


}
