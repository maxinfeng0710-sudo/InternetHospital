package com.zeroy.huamei.hospital.rpc.jiuzt.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescription;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescriptionSku;
import com.zeroy.huamei.hospital.rpc.jiuzt.mapper.JiuztPrescriptionMapper;
import com.zeroy.huamei.hospital.rpc.jiuzt.query.PrescriptionQuery;
import com.zeroy.huamei.hospital.rpc.jiuzt.query.ThirdUnionLinkQuery;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IJiuztPrescriptionService;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IJiuztPrescriptionSkuService;
import com.zeroy.huamei.hospital.rpc.jiuzt.util.RSAUtil;
import com.zeroy.huamei.hospital.prescription.dto.PrescriptionDTO;
import com.zeroy.huamei.hospital.prescription.dto.WesternPrescriptionItemDTO;
import com.zeroy.huamei.hospital.rpc.jiuzt.JiuztMallClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lty
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JiuztPrescriptionServiceImpl extends ServiceImpl<JiuztPrescriptionMapper, JiuztPrescription> implements IJiuztPrescriptionService {

    private final JiuztMallClient jiuztMallClient;
    private final IJiuztPrescriptionSkuService jiuztPrescriptionSkuService;

    @Override
    public Result savePrescription(PrescriptionDTO prescription, String downloadUrl) {
        if (prescription.getItems().size() == 0) {
            log.error("向九州通保存处方签异常。原处方数量为0");
            return Result.error("保存失败，数据异常。");
        }

        JiuztPrescription jiuztPrescriptionStepBegin = this.init(prescription.getId());

        // 获取公钥
        String publicKey = jiuztMallClient.getPublicKey();
        if (publicKey == null) {
            log.error("九州通：获取公钥失败");
            return Result.error("保存失败，获取药房公钥失败。");
        }

        PrescriptionQuery prescriptionQuery = new PrescriptionQuery(prescription);
        JiuztPrescription jiuztPrescriptionStepSavePrescription;
        try {
            log.info("加密处方签url:{}", downloadUrl);
            prescriptionQuery.setPrescriptionImageUrl(RSAUtil.encryptByPublicKey(downloadUrl, publicKey));
            jiuztPrescriptionStepSavePrescription = jiuztMallClient.savePrescriptionInfo(prescriptionQuery);
            jiuztPrescriptionStepSavePrescription.setId(jiuztPrescriptionStepBegin.getId());
        } catch (Exception e) {
            log.error("九州通：保存处方失败", e);
            return Result.error("保存失败，处方保存到药房失败。");
        }
        this.savePrescriptionSuccess(jiuztPrescriptionStepSavePrescription);

        // 查询商品
        JiuztPrescription jiuztPrescriptionStepQuerySpu = jiuztMallClient.getSku(prescription.getItems().stream().map(WesternPrescriptionItemDTO::getCodexJiuzt).collect(Collectors.toList()));

        Map<String, WesternPrescriptionItemDTO> prescriptionItemMap = prescription.getItems().stream().collect(Collectors.toMap(item -> item.getCodexJiuzt().getCode(), item -> item));
        boolean enough = true;
        String msg = "";
        for (JiuztPrescriptionSku sku : jiuztPrescriptionStepQuerySpu.getSkus()) {
            WesternPrescriptionItemDTO item = prescriptionItemMap.get(sku.getSkuId());
            enough = enough && sku.getStock().compareTo(item.getTotalDose()) >= 0;
            if (sku.getStock().compareTo(item.getTotalDose()) < 0) {
                msg += item.getGeneralName() + "，";
            }
            sku.setPrescriptionId(jiuztPrescriptionStepBegin.getId());
        }
        if (!enough) {
            log.error("九州通：查询商品接口，商品库存不足");
            msg = msg.substring(0, msg.length() - 2);
            msg += "当前库存不足";
            return Result.error(CommonConstant.SC_OK_200, msg);
        }
        jiuztPrescriptionSkuService.saveBatch(jiuztPrescriptionStepQuerySpu.getSkus());
        jiuztPrescriptionStepQuerySpu.setId(jiuztPrescriptionStepBegin.getId());
        this.querySpuSuccess(jiuztPrescriptionStepQuerySpu);

        // 查询三方渠道跳转链接，确认订单页
        ThirdUnionLinkQuery confirmOrderUrlQuery = new ThirdUnionLinkQuery(prescription.getPersonId(), jiuztPrescriptionStepSavePrescription.getPatientId(), jiuztPrescriptionStepSavePrescription.getJztClaimNo(), jiuztPrescriptionStepQuerySpu.getMerchantShopId());
        confirmOrderUrlQuery.setApiType(ThirdUnionLinkQuery.API_TYPE_CONFIRM);
        String confirmOrderUrl = jiuztMallClient.getOrderConfirmLink(confirmOrderUrlQuery, prescription.getTelephone());
        if (confirmOrderUrl == null) {
            return Result.error("保存失败，获取确认订单页链接失败。");
        }
        this.getConfirmOrderUrl(jiuztPrescriptionStepBegin.getId(), confirmOrderUrl);
        return Result.OK();
    }

    @Override
    public JiuztPrescription getByHmPrescriptionId(Long prescriptionId) {
        QueryWrapper<JiuztPrescription> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("hm_prescription_id", prescriptionId);
        return this.getOne(queryWrapper);
    }

    @Override
    public JiuztPrescription getByOrderNo(String orderNo) {
        return this.getBaseMapper().getByOrderNo(orderNo);
    }

    private void getConfirmOrderUrl(Long id, String confirmOrderUrl) {
        JiuztPrescription p = new JiuztPrescription();
        p.setId(id);
        p.setConfirmOrderUrl(confirmOrderUrl);
        p.setStep(JiuztPrescription.STEP_CONFIRM_ORDER_URL);
        p.setIsSuccess(true);
        this.updateById(p);
    }

    private void querySpuSuccess(JiuztPrescription p) {
        p.setStep(JiuztPrescription.STEP_QUERY_SPU);
        this.updateById(p);
    }

    private void savePrescriptionSuccess(JiuztPrescription p) {
        p.setStep(JiuztPrescription.STEP_SAVE_PRESCRIPTION);
        this.updateById(p);
    }

    private JiuztPrescription init(Long prescriptionId) {
        JiuztPrescription p = this.getByHmPrescriptionId(prescriptionId);
        if (p == null) {
            p = new JiuztPrescription(prescriptionId);
            this.save(p);
        }
        return p;
    }
}
