package com.zeroy.huamei.hospital.leechdomPurpose.service.impl;

import com.zeroy.huamei.hospital.leechdomPurpose.entity.LeechdomPurpose;
import com.zeroy.huamei.hospital.leechdomPurpose.mapper.LeechdomPurposeMapper;
import com.zeroy.huamei.hospital.leechdomPurpose.service.ILeechdomPurposeService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 药品用途
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class LeechdomPurposeServiceImpl extends ServiceImpl<LeechdomPurposeMapper, LeechdomPurpose> implements ILeechdomPurposeService {

}
