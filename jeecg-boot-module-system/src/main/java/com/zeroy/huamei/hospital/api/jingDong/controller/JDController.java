package com.zeroy.huamei.hospital.api.jingDong.controller;

import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import com.zeroy.huamei.hospital.api.jingDong.dto.JDTranceDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.express.service.HuameiExpressDetailServiceImpl;
import com.zeroy.huamei.hospital.express.service.HuameiExpressServiceImpl;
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
import com.zeroy.huamei.hospital.rpc.business.dto.ZhongYouCallBackDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.cheZhuPuZi.CheZhuPuZiExpressStatusDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangOrderStatusDTO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IOrderGoodsService;
import com.zeroy.huamei.shop.service.IShopOrderService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author jyc
 */
@Api(tags = "京东API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api")
@Slf4j
public class JDController {

    private final HuameiExpressDetailServiceImpl huameiExpressDetailService;
    private final IPrescriptionService prescriptionService;
    private final HuameiExpressServiceImpl huameiExpressService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final IShopOrderService shopOrderService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IBusinessSystemClient businessSystemClient;
    private final ICodexBaseService codexBaseService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final IOrderGoodsService orderGoodsService;

    /**
     * 物流轨迹推送
     */
    @RpcLog("物流轨迹推送")
    @PostMapping("/jdOrder/trace")
    public ApiResult syncMedicine(@RequestBody JDTranceDTO dto) {
        log.info("进入物流轨迹推送接口-------------------------");
        HuameiExpressDetail detail = new HuameiExpressDetail(dto);
        huameiExpressDetailService.save(detail);

        // 修改物流状态
        HuameiExpress huameiExpress = huameiExpressService.getByWaybillCode(dto.getWaybillCode());
        if (huameiExpress.getSource() == HuameiExpress.SOURCE_PRESCRIPTION) {
            HuameiOrder order = huameiOrderService.getById(huameiExpress.getOrderId());
            Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
            // 未发出
            if (HuameiExpressDetail.STATE_WAITING.contains(detail.getState())) {
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);
                statusWaitingBusinessCallBack(order, prescription);
            }
            // 已发出
            else if (HuameiExpressDetail.STATE_DISPENSING.contains(detail.getState())) {
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING);
                statusDispensingBusinessCallBack(order, prescription);
            }
            // 已送达
            else if (HuameiExpressDetail.STATE_SEND_POST.contains(detail.getState())) {
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST);
                statusSendPostBusinessCallBack(order, prescription);
            }
            prescriptionService.updateById(prescription);
        } else if (huameiExpress.getSource() == HuameiExpress.SOURCE_SHOP_QIANBS) {
            ShopOrder order = shopOrderService.getById(huameiExpress.getOrderId());
            // 未发出
            if (HuameiExpressDetail.STATE_WAITING.contains(detail.getState())) {
                order.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_WAITING);
                statusWaitingBusinessCallBack(order);
            }
            // 已发出
            else if (HuameiExpressDetail.STATE_DISPENSING.contains(detail.getState())) {
                order.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_DISPENSING);
                statusDispensingBusinessCallBack(order);
            }
            // 已送达
            else if (HuameiExpressDetail.STATE_SEND_POST.contains(detail.getState())) {
                order.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_SEND_POST);
                statusSendPostBusinessCallBack(order);
            }
            shopOrderService.updateById(order);
        }
        return ApiResult.success();
    }

    private void statusWaitingBusinessCallBack(HuameiOrder order, Prescription prescription) {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
        if (Channel.CHE_ZHU_PU_ZI.equals(interrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(interrogation.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 0);
            businessSystemClient.cheZhuPuZiExpressStatus(dto);
        }
        if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(interrogation.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 0);
            businessSystemClient.cheZhuPuZiExpressStatusThree(dto);
        }
    }

    private void statusWaitingBusinessCallBack(ShopOrder shopOrder) {
        if (Channel.CHE_ZHU_PU_ZI.equals(shopOrder.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(shopOrder.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(shopOrder.getThirdPartyId(), shopOrder.getId().longValue(), 0);
            businessSystemClient.cheZhuPuZiExpressStatus(dto);
        }
        if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(shopOrder.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(shopOrder.getThirdPartyId(), shopOrder.getId().longValue(), 0);
            businessSystemClient.cheZhuPuZiExpressStatusThree(dto);
        }
    }

    private void statusDispensingBusinessCallBack(HuameiOrder order, Prescription prescription) {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
        if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
            // 回调工银
            businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
        } else if (Channel.YAO_AN_KANG.equals(interrogation.getSource())) {
            YaoAnKangOrderStatusDTO dto = new YaoAnKangOrderStatusDTO(interrogation, order, prescription.getId(), 11);
            businessSystemClient.yaoAnKangOrderStatus(dto);
        } else if (Channel.CHE_ZHU_PU_ZI.equals(interrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(interrogation.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 1);
            businessSystemClient.cheZhuPuZiExpressStatus(dto);
        } else if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(interrogation.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 1);
            businessSystemClient.cheZhuPuZiExpressStatusThree(dto);
        }
    }

    private void statusSendPostBusinessCallBack(HuameiOrder order, Prescription prescription) {
        // 判断回调中邮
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
            ZhongYouCallBackDTO zyDTO = new ZhongYouCallBackDTO(interrogation, order, codexBaseList, new Date());
            businessSystemClient.zhongYouCallBack(zyDTO, interrogation.getId());
        } else if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
            // 回调工银
            businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
        } else if (Channel.YAO_AN_KANG.equals(interrogation.getSource())) {
            YaoAnKangOrderStatusDTO dto = new YaoAnKangOrderStatusDTO(interrogation, order, prescription.getId(), 20);
            businessSystemClient.yaoAnKangOrderStatus(dto);
        } else if (Channel.CHE_ZHU_PU_ZI.equals(interrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(interrogation.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 3);
            businessSystemClient.cheZhuPuZiExpressStatus(dto);
        } else if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(interrogation.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 3);
            businessSystemClient.cheZhuPuZiExpressStatusThree(dto);
        }
    }

    private void statusDispensingBusinessCallBack(ShopOrder shopOrder) {
        if (Channel.YAO_AN_KANG.equals(shopOrder.getSource())) {
            YaoAnKangOrderStatusDTO dto = new YaoAnKangOrderStatusDTO(shopOrder, 11);
            businessSystemClient.yaoAnKangOrderStatus(dto);
        } else if (Channel.CHE_ZHU_PU_ZI.equals(shopOrder.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(shopOrder.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(shopOrder.getThirdPartyId(), shopOrder.getId().longValue(), 1);
            businessSystemClient.cheZhuPuZiExpressStatus(dto);
        } else if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(shopOrder.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(shopOrder.getThirdPartyId(), shopOrder.getId().longValue(), 1);
            businessSystemClient.cheZhuPuZiExpressStatusThree(dto);
        }
    }

    private void statusSendPostBusinessCallBack(ShopOrder shopOrder) {
        // 判断回调中邮
        if (Channel.ZHONG_YOU.equals(shopOrder.getSource())) {
            List<OrderGoods> list = orderGoodsService.listByOrderId(shopOrder.getId());
            // 回调接口
            ZhongYouCallBackDTO zyDTO = new ZhongYouCallBackDTO(shopOrder, list, new Date());
            businessSystemClient.zhongYouCallBack(zyDTO, null);
        } else if (Channel.YAO_AN_KANG.equals(shopOrder.getSource())) {
            YaoAnKangOrderStatusDTO dto = new YaoAnKangOrderStatusDTO(shopOrder, 20);
            businessSystemClient.yaoAnKangOrderStatus(dto);
        } else if (Channel.CHE_ZHU_PU_ZI.equals(shopOrder.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(shopOrder.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(shopOrder.getThirdPartyId(), shopOrder.getId().longValue(), 3);
            businessSystemClient.cheZhuPuZiExpressStatus(dto);
        } else if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(shopOrder.getSource())) {
            CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(shopOrder.getThirdPartyId(), shopOrder.getId().longValue(), 3);
            businessSystemClient.cheZhuPuZiExpressStatusThree(dto);
        }
    }

}
