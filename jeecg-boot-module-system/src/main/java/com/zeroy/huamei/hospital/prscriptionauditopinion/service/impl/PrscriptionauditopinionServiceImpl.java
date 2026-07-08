package com.zeroy.huamei.hospital.prscriptionauditopinion.service.impl;

import com.zeroy.huamei.hospital.prscriptionauditopinion.entity.Prscriptionauditopinion;
import com.zeroy.huamei.hospital.prscriptionauditopinion.mapper.PrscriptionauditopinionMapper;
import com.zeroy.huamei.hospital.prscriptionauditopinion.service.IPrscriptionauditopinionService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 处方审核意见维护
 * @Author: zeroy-cloud
 * @Date:   2021-07-12
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class PrscriptionauditopinionServiceImpl extends ServiceImpl<PrscriptionauditopinionMapper, Prscriptionauditopinion> implements IPrscriptionauditopinionService {

}
