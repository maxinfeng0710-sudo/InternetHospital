package com.zeroy.huamei.hospital.thirdParty.shopAudit.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAudit;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAuditLog;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.mapper.ShopAuditMapper;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.req.ShopAuditReq;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.service.ShopAuditLogService;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.service.ShopAuditService;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.vo.ShopAuditListVO;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.vo.ShopAuditLogVO;
import io.micrometer.core.instrument.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author qyw
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class ShopAuditImpl extends ServiceImpl<ShopAuditMapper, ShopAudit> implements ShopAuditService {

    private final ShopAuditLogService shopAuditLogService;
    @Override
    public IPage<ShopAuditListVO> queryPage(ShopAuditReq query, IPage<ShopAuditListVO> page) {
        List<ShopAuditListVO> pageList = this.getBaseMapper().queryPageList(page, query);
        for(ShopAuditListVO shopAuditListVO :pageList){
            if(shopAuditListVO.getAuditStatus() == null){
                shopAuditListVO.setAuditStatus(ShopAudit.AUDIT_STATUS_TO_BE_UPDATED);
            } else {
                if(shopAuditListVO.getAuditStatus() == ShopAudit.AUDIT_STATUS_APPROVED){
                    if (shopAuditListVO.getAuditTime() != null) {
                        Calendar calendar = Calendar.getInstance();
                        calendar.add(Calendar.MONTH, -6);
                        Date sixMonthsAgo = calendar.getTime();
                        boolean isOverSixMonths = shopAuditListVO.getAuditTime().before(sixMonthsAgo);
                        if (isOverSixMonths) {
                            shopAuditListVO.setAuditStatus(ShopAudit.AUDIT_STATUS_TO_BE_UPDATED);
                            ShopAudit shopAudit = new ShopAudit();
                            shopAudit.setId(Integer.valueOf(shopAuditListVO.getId()));
                            shopAudit.setAuditStatus(ShopAudit.AUDIT_STATUS_TO_BE_UPDATED);
                            this.updateById(shopAudit);
                        }
                    }
                }
            }

        }
        return page.setRecords(pageList);
    }


    @Override
    public ShopAuditListVO queryDetails(ShopAuditReq query) throws MalformedURLException, UnsupportedEncodingException {
        IPage<ShopAuditListVO> result = new Page<>(1, 10);
        List<ShopAuditListVO> pageList = this.getBaseMapper().queryPageList(result, query);
        for(ShopAuditListVO shopAuditListVO :pageList){
            //展示
            if(shopAuditListVO.getId() != null) {
                if(shopAuditListVO.getAuditStatus() == ShopAudit.AUDIT_STATUS_PENDING) {
                    List<ShopAuditLog> shopAuditUploadedLogs = shopAuditLogService.list(new LambdaQueryWrapper<ShopAuditLog>()
                            .eq(ShopAuditLog::getShopAuditId, shopAuditListVO.getId())
                            .eq(ShopAuditLog::getUploadType, ShopAuditLog.UPLOAD_STATUS_UPLOADED)
                            .orderByDesc(ShopAuditLog::getUpdateTime));
                    if (shopAuditUploadedLogs.size() > 0) {
                        shopAuditListVO.setShopAuditLogUploaded(shopAuditUploadedLogs.get(0));
                    }
                }
                List<Integer> auditStatus = new ArrayList<>();
                auditStatus.add(ShopAudit.AUDIT_STATUS_APPROVED);
                auditStatus.add(ShopAudit.AUDIT_STATUS_REJECTED);
                auditStatus.add(ShopAudit.AUDIT_STATUS_TO_BE_UPDATED);
                List<ShopAuditLog> shopAuditLogs = shopAuditLogService.list(new LambdaQueryWrapper<ShopAuditLog>()
                        .eq(ShopAuditLog::getShopAuditId, shopAuditListVO.getId())
                        .in(ShopAuditLog::getAuditStatus, auditStatus)
                        .orderByDesc(ShopAuditLog::getUpdateTime));
                Map<String, List<ShopAuditLog>> groupedByBatch = shopAuditLogs.stream()
                        .collect(Collectors.groupingBy(
                                log -> {
                                    String batchNumber = log.getBatchNumber();
                                    return batchNumber != null ? batchNumber : "DEFAULT_BATCH";
                                },
                                LinkedHashMap::new,
                                Collectors.toList()
                        ));
                List<ShopAuditLogVO> resultList = new ArrayList<>();
                for (Map.Entry<String, List<ShopAuditLog>> entry : groupedByBatch.entrySet()) {
                    ShopAuditLogVO vo = new ShopAuditLogVO();
                    List<ShopAuditLog> logs = entry.getValue();
                    for (ShopAuditLog log : logs) {
                        vo.setAuditStatus(log.getAuditStatus());
                        vo.setQualification(log.getQualification());
                        URL url = new URL( vo.getQualification());
                        String path = url.getPath();
                        String decodedPath = URLDecoder.decode(path, StandardCharsets.UTF_8.name());
                        int lastSlashIndex = decodedPath.lastIndexOf('/');
                        if (lastSlashIndex != -1 && lastSlashIndex < decodedPath.length() - 1) {
                            String imageName = decodedPath.substring(lastSlashIndex + 1);
                            vo.setQualificationName(imageName);
                        }
                        if(StringUtils.isNotBlank(log.getRejectReason())){
                            vo.setRejectReason(log.getRejectReason());
                        }
                        if (log.getUploadType() == ShopAuditLog.UPLOAD_STATUS_UPLOADED) {
                            vo.setUploadTypeName("上传人");
                            vo.setUploadName(log.getAuditName());
                            vo.setUpdateTime(log.getUpdateTime());
                        } else if (log.getUploadType() == ShopAuditLog.UPLOAD_STATUS_SUBMITTED) {
                            vo.setAuditTypeName("审核人");
                            vo.setAuditName(log.getAuditName());
                            vo.setAuditTime(log.getAuditTime());
                        }
                    }
                    resultList.add(vo);
                }
                shopAuditListVO.setShopAuditLogVoList(resultList);
            }
            if(shopAuditListVO.getAuditStatus() == null){
                shopAuditListVO.setAuditStatus(ShopAudit.AUDIT_STATUS_TO_BE_UPDATED);
            } else {
                if(shopAuditListVO.getAuditStatus() == ShopAudit.AUDIT_STATUS_APPROVED){
                    if (shopAuditListVO.getAuditTime() != null) {
                        Calendar calendar = Calendar.getInstance();
                        calendar.add(Calendar.MONTH, -6);
                        Date sixMonthsAgo = calendar.getTime();
                        boolean isOverSixMonths = shopAuditListVO.getAuditTime().before(sixMonthsAgo);
                        if (isOverSixMonths) {
                            shopAuditListVO.setAuditStatus(ShopAudit.AUDIT_STATUS_TO_BE_UPDATED);
                        }
                    } else {
                        shopAuditListVO.setAuditStatus(ShopAudit.AUDIT_STATUS_TO_BE_UPDATED);
                    }
                }
            }

        }
        return pageList.get(0);
    }
}
