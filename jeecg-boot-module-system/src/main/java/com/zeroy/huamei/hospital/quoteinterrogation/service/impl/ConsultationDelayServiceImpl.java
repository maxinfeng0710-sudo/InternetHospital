package com.zeroy.huamei.hospital.quoteinterrogation.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.ConsultationDelay;
import com.zeroy.huamei.hospital.quoteinterrogation.mapper.ConsultationDelayMapper;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IConsultationDelayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description: 患者咨询延期
 * @Author: jeecg-boot
 * @Date:   2024-10-22
 * @Version: V1.0
 */
@Service
@DS("hmService")
@Slf4j
@RequiredArgsConstructor
public class ConsultationDelayServiceImpl extends ServiceImpl<ConsultationDelayMapper, ConsultationDelay> implements IConsultationDelayService {



}
