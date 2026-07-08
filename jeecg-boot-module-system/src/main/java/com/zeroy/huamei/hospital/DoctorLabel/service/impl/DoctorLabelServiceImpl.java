package com.zeroy.huamei.hospital.DoctorLabel.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.DoctorLabel.entity.DoctorLabel;
import com.zeroy.huamei.hospital.DoctorLabel.mapper.DoctorLabelMapper;
import com.zeroy.huamei.hospital.DoctorLabel.service.IDoctorLabelService;
import org.springframework.stereotype.Service;

/**
 * @Description: 医生标签表
 * @Author: zeroy-cloud
 * @Date: 2025-07-21
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class DoctorLabelServiceImpl extends ServiceImpl<DoctorLabelMapper, DoctorLabel> implements IDoctorLabelService {

}
