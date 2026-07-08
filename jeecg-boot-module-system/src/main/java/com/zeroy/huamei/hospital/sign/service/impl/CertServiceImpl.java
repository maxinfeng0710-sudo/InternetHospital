package com.zeroy.huamei.hospital.sign.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.sign.entity.Cert;
import com.zeroy.huamei.hospital.sign.mapper.CertMapper;
import com.zeroy.huamei.hospital.sign.service.ICertService;
import org.springframework.stereotype.Service;


@Service
@DS("hmService")
public class CertServiceImpl extends ServiceImpl<CertMapper, Cert> implements ICertService {

}
