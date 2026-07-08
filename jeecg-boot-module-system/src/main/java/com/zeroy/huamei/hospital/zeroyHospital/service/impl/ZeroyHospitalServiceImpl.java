package com.zeroy.huamei.hospital.zeroyHospital.service.impl;

import com.zeroy.huamei.hospital.zeroyHospital.entity.ZeroyHospital;
import com.zeroy.huamei.hospital.zeroyHospital.mapper.ZeroyHospitalMapper;
import com.zeroy.huamei.hospital.zeroyHospital.service.IZeroyHospitalService;

import java.util.HashMap;

import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 医院机构表
 * @Author: zeroy-cloud
 * @Date:   2021-07-02
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class ZeroyHospitalServiceImpl extends ServiceImpl<ZeroyHospitalMapper, ZeroyHospital> implements IZeroyHospitalService {

}
