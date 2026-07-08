package com.zeroy.huamei.hospital.jiuzt.express.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.jiuzt.express.entity.JiuztExpressDetail;
import com.zeroy.huamei.hospital.jiuzt.express.mapper.JiuztExpressDetailMapper;
import com.zeroy.huamei.hospital.jiuzt.express.service.IJiuztExpressDetailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class JiuztExpressDetailServiceImpl extends ServiceImpl<JiuztExpressDetailMapper, JiuztExpressDetail> implements IJiuztExpressDetailService {

}
