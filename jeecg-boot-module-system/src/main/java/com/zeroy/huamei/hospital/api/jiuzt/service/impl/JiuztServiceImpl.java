package com.zeroy.huamei.hospital.api.jiuzt.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import com.zeroy.huamei.hospital.api.jiuzt.dto.BaseParam;
import com.zeroy.huamei.hospital.api.jiuzt.dto.DeliverySyncParam;
import com.zeroy.huamei.hospital.api.jiuzt.dto.ProductSyncParam;
import com.zeroy.huamei.hospital.api.jiuzt.entity.CodexSync;
import com.zeroy.huamei.hospital.api.jiuzt.service.ICodexSyncService;
import com.zeroy.huamei.hospital.api.jiuzt.service.IJiuztService;
import com.zeroy.huamei.hospital.api.jiuzt.util.SignUtil;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.codex.mapper.CodexJiuztMapper;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescription;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IJiuztPrescriptionService;
import com.zeroy.huamei.hospital.jiuzt.express.entity.JiuztExpress;
import com.zeroy.huamei.hospital.jiuzt.express.entity.JiuztExpressDetail;
import com.zeroy.huamei.hospital.jiuzt.express.service.IJiuztExpressDetailService;
import com.zeroy.huamei.hospital.jiuzt.express.service.IJiuztExpressService;
import com.zeroy.huamei.hospital.jiuzt.order.entity.JiuztOrder;
import com.zeroy.huamei.hospital.jiuzt.order.service.IJiuztOrderService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class JiuztServiceImpl extends ServiceImpl<CodexJiuztMapper, CodexJiuzt> implements IJiuztService {

    private final IJiuztExpressService jiuztExpressService;
    private final IJiuztExpressDetailService jiuztExpressDetailService;
    private final IJiuztOrderService orderService;
    private final ICodexSyncService codexSyncService;
    private final IPrescriptionService westernPrescriptionService;
    private final IJiuztPrescriptionService jiuztPrescriptionService;


    @Override
    public ApiResult.CodeEnum syncLogistics(DeliverySyncParam param) {
        log.info(param.toString());
        JiuztOrder order = orderService.getByOrderNo(param.getOrderCode());
        if (order == null) {
            return ApiResult.CodeEnum.FAIL;
        }
        ApiResult.CodeEnum result = this.checkParam(param);
        if (result != ApiResult.CodeEnum.SUCCESS) {
            return result;
        }
        List<JiuztExpress> expresses = param.getOrderPackageList().stream().map(JiuztExpress::new).collect(Collectors.toList());
        for (JiuztExpress express : expresses) {
            express.setOrderNo(param.getOrderCode());
        }
        jiuztExpressService.saveBatch(expresses);

        List<JiuztExpressDetail> details = new ArrayList<>();
        for (JiuztExpress express : expresses) {
            for (JiuztExpressDetail detail : express.getDetails()) {
                detail.setExpressId(express.getId());
            }
            details.addAll(express.getDetails());
        }
        jiuztExpressDetailService.saveBatch(details);

        JiuztPrescription prescription = jiuztPrescriptionService.getById(order.getJiuztPrescriptionId());
        westernPrescriptionService.dispensingStatus(prescription.getHmPrescriptionId(), ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING);
        return result;
    }

    @Override
    public ApiResult.CodeEnum syncMedicine(ProductSyncParam param) {
        log.info(param.toString());
        ApiResult.CodeEnum result = this.checkParam(param);
        if (result != ApiResult.CodeEnum.SUCCESS) {
            return result;
        }
        List<CodexSync> syncList = param.getStandardProInfoList().stream().map(CodexSync::new).collect(Collectors.toList());
        codexSyncService.saveBatch(syncList);
        return result;
    }


    private ApiResult.CodeEnum checkParam(ProductSyncParam param) {
        ApiResult.CodeEnum checkResult = this.checkBaseParam(param);
        if (checkResult != ApiResult.CodeEnum.SUCCESS) {
            return checkResult;
        }
        if (param.getStandardProInfoList() == null || param.getStandardProInfoList().size() == 0) {
            log.error("缺少必要参数：{}", param);
            return ApiResult.CodeEnum.FAIL;
        }

        return ApiResult.CodeEnum.SUCCESS;
    }

    private ApiResult.CodeEnum checkParam(DeliverySyncParam param) {
        ApiResult.CodeEnum checkResult = this.checkBaseParam(param);
        if (checkResult != ApiResult.CodeEnum.SUCCESS) {
            return checkResult;
        }
        if (StrUtil.isBlank(param.getOrderCode()) || param.getOrderPackageList() == null || param.getOrderPackageList().size() == 0) {
            log.error("缺少必要参数：{}", param);
            return ApiResult.CodeEnum.FAIL;
        }
        return ApiResult.CodeEnum.SUCCESS;
    }

    private ApiResult.CodeEnum checkBaseParam(BaseParam param) {
        if (StrUtil.isBlank(param.getAppkey()) || StrUtil.isBlank(param.getSign()) || param.getTime() == null) {
            log.error("缺少必要参数：{}", param);
            return ApiResult.CodeEnum.FAIL;
        }
        if (!ConstantUtil.JIUZT_APP_KEY.equals(param.getAppkey())) {
            log.error("appKey不一致：本地appKey：{}，远程appKey：{}", ConstantUtil.JIUZT_APP_KEY, param.getAppkey());
            return ApiResult.CodeEnum.FAIL;
        }
        if (!SignUtil.getSign(param.getTime()).equals(param.getSign())) {
            log.error("签名校验失败：正确签名：{}，本次签名：{}", SignUtil.getSign(param.getTime()), param.getSign());
            return ApiResult.CodeEnum.SIGN_ERROR;
        }
        return ApiResult.CodeEnum.SUCCESS;
    }

}
