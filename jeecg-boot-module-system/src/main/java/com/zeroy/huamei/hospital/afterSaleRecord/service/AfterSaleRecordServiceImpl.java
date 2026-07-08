package com.zeroy.huamei.hospital.afterSaleRecord.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.afterSaleRecord.entity.AfterSaleRecord;
import com.zeroy.huamei.hospital.afterSaleRecord.mapper.AfterSaleRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author qyw
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class AfterSaleRecordServiceImpl extends ServiceImpl<AfterSaleRecordMapper, AfterSaleRecord> {


}
