package com.zeroy.huamei.hospital.thirdParty.shopAudit.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAuditLog;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.mapper.ShopAuditLogMapper;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.service.ShopAuditLogService;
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
public class ShopAuditLogImpl extends ServiceImpl<ShopAuditLogMapper, ShopAuditLog> implements ShopAuditLogService {


}
