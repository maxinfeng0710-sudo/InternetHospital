package com.zeroy.huamei.hospital.thirdParty.shopAudit.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAudit;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.req.ShopAuditReq;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.vo.ShopAuditListVO;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;

/**
 * @author qyw
 */
public interface ShopAuditService extends IService<ShopAudit> {


    IPage<ShopAuditListVO> queryPage(ShopAuditReq query, IPage<ShopAuditListVO> page);

    ShopAuditListVO queryDetails(ShopAuditReq query) throws MalformedURLException, UnsupportedEncodingException;
}
