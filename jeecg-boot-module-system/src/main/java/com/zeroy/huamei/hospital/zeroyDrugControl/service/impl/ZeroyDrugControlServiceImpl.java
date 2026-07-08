package com.zeroy.huamei.hospital.zeroyDrugControl.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.zeroyDrugControl.entity.ZeroyDrugControl;
import com.zeroy.huamei.hospital.zeroyDrugControl.mapper.ZeroyDrugControlMapper;
import com.zeroy.huamei.hospital.zeroyDrugControl.service.IZeroyDrugControlService;
import org.springframework.stereotype.Service;

/**
 * @Description: 药品管制表
 * @Author: zeroy-cloud
 * @Date:   2024-10-15
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class ZeroyDrugControlServiceImpl extends ServiceImpl<ZeroyDrugControlMapper, ZeroyDrugControl> implements IZeroyDrugControlService {

}
