package com.zeroy.huamei.hospital.zeroyAdverseEvent.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.zeroyAdverseEvent.entity.ZeroyAdverseEvent;
import com.zeroy.huamei.hospital.zeroyAdverseEvent.mapper.ZeroyAdverseEventMapper;
import com.zeroy.huamei.hospital.zeroyAdverseEvent.service.IZeroyAdverseEventService;
import org.springframework.stereotype.Service;

/**
 * @Description: 不良记录表
 * @Author: zeroy-cloud
 * @Date:   2024-10-15
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class ZeroyAdverseEventServiceImpl extends ServiceImpl<ZeroyAdverseEventMapper, ZeroyAdverseEvent> implements IZeroyAdverseEventService {

}
