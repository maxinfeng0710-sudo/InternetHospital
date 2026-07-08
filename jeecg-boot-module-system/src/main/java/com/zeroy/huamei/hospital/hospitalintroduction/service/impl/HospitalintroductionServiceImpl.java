package com.zeroy.huamei.hospital.hospitalintroduction.service.impl;

import com.zeroy.huamei.hospital.hospitalintroduction.entity.Hospitalintroduction;
import com.zeroy.huamei.hospital.hospitalintroduction.mapper.HospitalintroductionMapper;
import com.zeroy.huamei.hospital.hospitalintroduction.service.IHospitalintroductionService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 医院简介
 * @Author: zeroy-cloud
 * @Date:   2021-07-13
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class HospitalintroductionServiceImpl extends ServiceImpl<HospitalintroductionMapper, Hospitalintroduction> implements IHospitalintroductionService {

}
