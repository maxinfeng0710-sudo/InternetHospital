package com.zeroy.huamei.hospital.leechdomDosage.service.impl;

import com.zeroy.huamei.hospital.leechdomDosage.entity.LeechdomDosage;
import com.zeroy.huamei.hospital.leechdomDosage.mapper.LeechdomDosageMapper;
import com.zeroy.huamei.hospital.leechdomDosage.service.ILeechdomDosageService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 药品剂型
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class LeechdomDosageServiceImpl extends ServiceImpl<LeechdomDosageMapper, LeechdomDosage> implements ILeechdomDosageService {

}
