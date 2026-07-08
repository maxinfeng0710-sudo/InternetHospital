package com.zeroy.huamei.hospital.jiuzt.express.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.rpc.business.dto.ZhongYouCallBackDTO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescription;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IJiuztPrescriptionService;
import com.zeroy.huamei.hospital.jiuzt.express.entity.JiuztExpress;
import com.zeroy.huamei.hospital.jiuzt.express.entity.JiuztExpressStatus;
import com.zeroy.huamei.hospital.jiuzt.express.mapper.JiuztExpressMapper;
import com.zeroy.huamei.hospital.jiuzt.express.service.IJiuztExpressService;
import com.zeroy.huamei.hospital.jiuzt.express.service.IJiuztExpressStatusService;
import com.zeroy.huamei.hospital.jiuzt.express.vo.JiuztExpressStatusVO;
import com.zeroy.huamei.hospital.jiuzt.order.entity.JiuztOrder;
import com.zeroy.huamei.hospital.jiuzt.order.service.IJiuztOrderService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class JiuztExpressServiceImpl extends ServiceImpl<JiuztExpressMapper, JiuztExpress> implements IJiuztExpressService {

    private final IJiuztExpressStatusService jiuztExpressStatusService;
    private final IJiuztOrderService jiuztOrderService;
    private final IJiuztPrescriptionService jiuztPrescriptionService;
    private final IPrescriptionService prescriptionService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final ICodexBaseService codexBaseService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final IBusinessSystemClient businessSystemClient;
    private final HuameiOrderServiceImpl huameiOrderService;

    @Override
    public IPage<JiuztExpressStatusVO> pageStatus(Page<JiuztExpressStatusVO> page, Integer status) {
        return this.getBaseMapper().pageStatus(status, page);
    }

    @Override
    public boolean changeStatus(Long expressId) {
        JiuztExpressStatus expressStatus = jiuztExpressStatusService.getByExpressId(expressId);
        if (expressStatus == null) {
            expressStatus = new JiuztExpressStatus(expressId);
            jiuztExpressStatusService.save(expressStatus);
            this.changePrescriptionStatus(expressId, JiuztExpressStatus.STATUS_RECEIVE);
            zhongYouCallBack(expressId);
            return true;
        }
        expressStatus.setStatus(expressStatus.getStatus() == JiuztExpressStatus.STATUS_SEND ? JiuztExpressStatus.STATUS_RECEIVE : JiuztExpressStatus.STATUS_SEND);
        jiuztExpressStatusService.updateById(expressStatus);
        this.changePrescriptionStatus(expressId, expressStatus.getStatus());
        // 修改处方状态
        return true;
    }

    private void zhongYouCallBack(Long expressId) {
        JiuztExpress express = this.getById(expressId);
        JiuztOrder jiuztOrder = jiuztOrderService.getByOrderNo(express.getOrderNo());
        JiuztPrescription jiuztPrescription = jiuztPrescriptionService.getById(jiuztOrder.getJiuztPrescriptionId());
        Prescription prescription = prescriptionService.getById(jiuztPrescription.getHmPrescriptionId());
        HuameiOrder order = huameiOrderService.getByPrescriptionId(prescription.getId());
        QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
        if (Channel.ZHONG_YOU.equals(interrogation.getSource())) {
            List<CodexBase> codexBaseList = new ArrayList<>();
            if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
                List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
                codexBaseList = codexBaseService.listByIds(items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()));
            } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
                codexBaseList = codexBaseService.listByIds(items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()));
            }

            // 回调接口
            ZhongYouCallBackDTO dto = new ZhongYouCallBackDTO(interrogation, order, codexBaseList, new Date());
            businessSystemClient.zhongYouCallBack(dto, interrogation.getId());
        }
    }

    private void changePrescriptionStatus(Long expressId, Integer status) {
        JiuztExpress jiuztExpress = this.getById(expressId);
        JiuztOrder jiuztOrder = jiuztOrderService.getByOrderNo(jiuztExpress.getOrderNo());
        JiuztPrescription jiuztPrescription = jiuztPrescriptionService.getById(jiuztOrder.getJiuztPrescriptionId());
        int expressStatus = status == JiuztExpressStatus.STATUS_SEND ?
                ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING :ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST;
        prescriptionService.update(
                new LambdaUpdateWrapper<Prescription>()
                        .eq(Prescription::getId, jiuztPrescription.getHmPrescriptionId())
                        .set(Prescription::getExpressStatus, expressStatus)
        );

    }
}
