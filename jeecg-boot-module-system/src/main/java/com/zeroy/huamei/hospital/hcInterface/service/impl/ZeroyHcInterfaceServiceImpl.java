package com.zeroy.huamei.hospital.hcInterface.service.impl;

import com.zeroy.huamei.hospital.hcInterface.entity.ZeroyHcInterface;
import com.zeroy.huamei.hospital.hcInterface.mapper.ZeroyHcInterfaceMapper;
import com.zeroy.huamei.hospital.hcInterface.service.IZeroyHcInterfaceService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 卫健委接口调用记录
 * @Author: zeroy-cloud
 * @Date:   2022-05-17
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class ZeroyHcInterfaceServiceImpl extends ServiceImpl<ZeroyHcInterfaceMapper, ZeroyHcInterface> implements IZeroyHcInterfaceService {

}
