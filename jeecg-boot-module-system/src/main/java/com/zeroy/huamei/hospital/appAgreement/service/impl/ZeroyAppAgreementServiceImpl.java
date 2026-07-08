package com.zeroy.huamei.hospital.appAgreement.service.impl;

import com.zeroy.huamei.hospital.appAgreement.entity.ZeroyAppAgreement;
import com.zeroy.huamei.hospital.appAgreement.mapper.ZeroyAppAgreementMapper;
import com.zeroy.huamei.hospital.appAgreement.service.IZeroyAppAgreementService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 客户端用户协议
 * @Author: zeroy-cloud
 * @Date:   2022-05-19
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class ZeroyAppAgreementServiceImpl extends ServiceImpl<ZeroyAppAgreementMapper, ZeroyAppAgreement> implements IZeroyAppAgreementService {

}
