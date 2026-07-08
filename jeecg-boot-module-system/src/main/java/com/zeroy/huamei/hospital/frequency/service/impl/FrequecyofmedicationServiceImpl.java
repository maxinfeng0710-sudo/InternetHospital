package com.zeroy.huamei.hospital.frequency.service.impl;

import com.zeroy.huamei.hospital.frequency.entity.Frequency;
import com.zeroy.huamei.hospital.frequency.mapper.FrequencyMapper;
import com.zeroy.huamei.hospital.frequency.service.IFrequencyService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 用药频次
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class FrequecyofmedicationServiceImpl extends ServiceImpl<FrequencyMapper, Frequency> implements IFrequencyService {

}
