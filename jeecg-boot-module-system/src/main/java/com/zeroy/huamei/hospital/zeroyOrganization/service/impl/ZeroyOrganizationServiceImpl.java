package com.zeroy.huamei.hospital.zeroyOrganization.service.impl;

import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.mapper.ZeroyOrganizationMapper;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 科室管理
 * @Author: zeroy-cloud
 * @Date:   2021-07-03
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class ZeroyOrganizationServiceImpl extends ServiceImpl<ZeroyOrganizationMapper, ZeroyOrganization> implements IZeroyOrganizationService {

}
