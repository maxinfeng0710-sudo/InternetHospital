package com.zeroy.huamei.hospital.optometry.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.optometry.entity.Optometry;
import com.zeroy.huamei.hospital.optometry.mapper.OptometryMapper;
import com.zeroy.huamei.hospital.optometry.service.OptometryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author MXF
 * @date 2023/12/21
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
public class OptometryServiceImpl extends ServiceImpl<OptometryMapper, Optometry> implements OptometryService {
}
