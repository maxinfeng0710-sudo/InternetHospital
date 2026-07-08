package com.zeroy.huamei.hospital.order.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexDingDang;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoTemp;
import com.zeroy.huamei.hospital.codex.mapper.CodexDingDangMapper;
import com.zeroy.huamei.hospital.codex.mapper.CodexWeibaoMapper;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoTempService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.mapper.HuameiOrderMapper;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopLocationQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.DdkyBaseResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopLocationQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.service.DdkyShopApiService;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoCreateOrderRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoShopRespDTO;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.message.websocket.WebSocket;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class HuameiOrderServiceImpl extends ServiceImpl<HuameiOrderMapper, HuameiOrder> {

    private final IPrescriptionService prescriptionService;
    private final WebSocket webSocket;
    private final IPharmacyService pharmacyService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final ICodexBaseService codexBaseService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final IPharmacyMenuService pharmacyMenuService;
    private final ITelephoneMaintenanceService telephoneMaintenanceService;
    private final IPersonAddressService personAddressService;
    private final CodexWeibaoMapper codexWeibaoMapper;
    private final ICodexWeibaoTempService codexWeibaoTempService;
    private final WeiBaoClient weiBaoClient;
    private final DdkyShopApiService ddkyShopApiService;
    private final CodexDingDangMapper codexDingDangMapper;
    private final HuameiOrderMapper huameiOrderMapper;

    public HuameiOrder getByPrescriptionId(Long prescriptionId) {
        return this.getOne(
                new LambdaQueryWrapper<HuameiOrder>()
                        .eq(HuameiOrder::getPrescriptionId, prescriptionId),
                false
        );
    }

    public void sendNotice(HuameiOrder order) {
        // 发送通知
        sendWebSocketMsg(order);
    }

    private void sendWebSocketMsg(HuameiOrder order) {
        Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
        Pharmacy pharmacy = pharmacyService.getBySource(prescription.getMedicalSource());
        webSocket.sendMessageToUser(pharmacy.getClerk(),"有新的互联网医院处方，请及时处理");
        this.sendSmsClerk(pharmacy);
    }

    /**
     * 发送短信通知店员
     * @param pharmacy 药店信息
     * @return
     */
    public void sendSmsClerk(Pharmacy pharmacy){
        if(pharmacy != null){
            log.info("发送短信通知店员");
            Integer source = pharmacy.getSource();
            if(CodexBase.SOURCE_QIANBS  == source ){
                telephoneMaintenanceService.sendToCustomerService("", "QBSYF");
            } else if(CodexBase.SOURCE_YAOFANGWANG == source ){
                telephoneMaintenanceService.sendToCustomerService("", "YFW");
            } else if(CodexBase.SOURCE_HFQC  == source){
                telephoneMaintenanceService.sendToCustomerService("", "HFQC");
            } else if(CodexBase.SOURCE_WEIBAO_AGGREGATE == source){
                telephoneMaintenanceService.notice("WBJHTCYF");
            }
        }
    }

    public HuameiOrder getByOutTradeNo(String outTradeNo) {
        return this.getOne(
                new LambdaQueryWrapper<HuameiOrder>()
                        .eq(HuameiOrder::getOutTradeNo, outTradeNo),
                false
        );
    }

    public HuameiOrder getByFeeOutTradeNo(String outTradeNo) {
        return this.getOne(
                new LambdaQueryWrapper<HuameiOrder>()
                        .eq(HuameiOrder::getFeeOutTradeNo, outTradeNo),
                false
        );
    }

    public HuameiOrder getByFeeTransactionNo(String feeTransactionNo) {
        return this.getOne(
                new LambdaQueryWrapper<HuameiOrder>()
                        .eq(HuameiOrder::getFeeTransactionNo, feeTransactionNo),
                false
        );
    }

    public HuameiOrder getThirdPartyId(String thirdPartyId) {
        return this.getOne(
                new LambdaQueryWrapper<HuameiOrder>()
                        .eq(HuameiOrder::getOutTradeNo, thirdPartyId),
                false
        );
    }

    public void updateWeibaoPrice(HuameiOrder order, WeiBaoCreateOrderRespDTO resp) {

        order = this.getById(order.getId());
        Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());

        Pharmacy pharmacy = pharmacyService.getBySource(CodexBase.SOURCE_WEIBAO);
        PharmacyChannelConfig config = pharmacyChannelConfigService.getByChannel(quoteInterrogation.getSource());
        PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(config, pharmacy.getId());


        // 1.更新订单价格
        BigDecimal medicalAmount = new BigDecimal(resp.getTotalProductAmount());
        medicalAmount = medicalAmount
                .multiply(new BigDecimal(menu.getDiscount()))
                .divide(new BigDecimal("100"), 2, RoundingMode.DOWN);

        order.setMedicalAmount(medicalAmount);
        order.setExpressAmount(new BigDecimal(resp.getTotalFreight()));
        if ((Channel.CHE_ZHU_PU_ZI.equals(quoteInterrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(quoteInterrogation.getSource()))
                && medicalAmount.compareTo(new BigDecimal("68")) >= 0) {
            order.setExpressDiscount(new BigDecimal(order.getExpressAmount().toString()));
            order.setExpressAmount(BigDecimal.ZERO);
        }
        if ((Channel.CHUN_YUN_YI_LIAO.equals(quoteInterrogation.getSource()))) {
            BigDecimal expressAmount = order.getExpressAmount();
            BigDecimal threshold = new BigDecimal("6");
            BigDecimal discount = expressAmount.compareTo(threshold) <= 0
                    ? expressAmount
                    : threshold;
            if (expressAmount.compareTo(threshold) > 0) {
                BigDecimal discounts  = expressAmount.subtract(threshold);
                order.setExpressDiscount(discounts);
            }
            order.setExpressAmount(discount);
        }
        order.setTotalAmount(medicalAmount.add(order.getExpressAmount()));

        this.updateById(order);

        // 2.更新单个药品价格
        List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());

        Map<String, WeiBaoCreateOrderRespDTO.Product> productMap = resp.getOrderProductInfos().stream()
                .collect(Collectors.toMap(WeiBaoCreateOrderRespDTO.Product::getProductCode, t -> t));

        for (WesternPrescriptionItem item : items) {
            CodexWeibao weibao = codexBaseService.getWeibaoByBaseId(item.getCodexId());
            WeiBaoCreateOrderRespDTO.Product product = productMap.get(weibao.getProductCode());
            item.setRetailPrice(product.getPrice()
                    .multiply(new BigDecimal(menu.getDiscount()))
                    .divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
            item.setTotalPrice(product.getTotalPrice()
                    .multiply(new BigDecimal(menu.getDiscount()))
                    .divide(new BigDecimal("100"), 2, RoundingMode.DOWN));
        }
        westernPrescriptionItemService.updateBatchById(items);
    }

    public List<PersonAddress> getMyAddress(Long orderId, String wechatId) throws Exception {
        List<PersonAddress> list = personAddressService.listByWeChatId(wechatId);
        for (PersonAddress personAddress : list) {
            personAddress.setCover(true);
        }
        if (orderId == null) {
            return list;
        }

        HuameiOrder order = this.getById(orderId);
        Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
        List<CodexBase> codexBaseList = new ArrayList<>();
        WesternPrescriptionItem westernPrescriptionItem = null;
        if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
            List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
            codexBaseList = codexBaseService.listByIds(items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()));
        } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
            List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
            codexBaseList = codexBaseService.listByIds(items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()));
            westernPrescriptionItem = items.get(0);
        }
        CodexBase codexBase = codexBaseList.get(0);
        if (codexBase.getSource() == CodexBase.SOURCE_WEIBAO) {
            CodexWeibao codexWeibao = codexWeibaoMapper.selectOne(
                    new LambdaQueryWrapper<CodexWeibao>()
                            .eq(CodexWeibao::getBaseId, codexBase.getId())
            );
            CodexWeibaoTemp weibaoTemp = codexWeibaoTempService.getByProductCode(codexWeibao.getProductCode());
            for (PersonAddress personAddress : list) {
                if (personAddress.isHkOrMacaoOrTaiWan()) {
                    personAddress.setCover(false);
                    continue;
                }
                List<WeiBaoShopRespDTO> shops = weiBaoClient.shop(personAddress.getLng(), personAddress.getLat());
                personAddress.setCover(false);
                for (WeiBaoShopRespDTO shop : shops) {
                    if (shop.getShopId().equals(weibaoTemp.getShopId())
                            && shop.getMerchantId().equals(weibaoTemp.getMerchantId())) {
                        personAddress.setCover(true);
                        break;
                    }
                }
            }
        } else if (codexBase.getSource() == CodexBase.SOURCE_DINGDANG) {
            CodexDingDang codexDingDang = codexDingDangMapper.selectOne(
                    new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getBaseId, codexBase.getId())
            );
            for (PersonAddress personAddress : list) {
                if (personAddress.isHkOrMacaoOrTaiWan()) {
                    personAddress.setCover(false);
                    continue;
                }
                ShopLocationQueryRequest request = ShopLocationQueryRequest.builder()
                        .longitude(personAddress.getLng())
                        .latitude(personAddress.getLat())
                        .build();
                DdkyBaseResponse<ShopLocationQueryResponse> response = ddkyShopApiService.queryShopByLocation(request);
                if (response.isSuccess()) {
                    ShopLocationQueryResponse data = response.getData();
                    List<ShopLocationQueryResponse.ShopInfo> allShopList = new ArrayList<>();
                    ShopLocationQueryResponse.ShopInfo singleShop = data.getShop();
                    if (singleShop != null) {
                        allShopList.add(singleShop);
                    }
                    List<ShopLocationQueryResponse.ShopInfo> shopInfoList = data.getShopInfoList();
                    if (shopInfoList != null && !shopInfoList.isEmpty()) {
                        allShopList.addAll(shopInfoList);
                    }
                    List<ShopLocationQueryResponse.ShopInfo> distinctShopList = allShopList.stream()
                            .filter(shop -> shop != null && shop.getShopId() != null)
                            .collect(Collectors.toMap(
                                    ShopLocationQueryResponse.ShopInfo::getShopId,
                                    shop -> shop,
                                    (oldVal, newVal) -> oldVal
                            ))
                            .values()
                            .stream()
                            .collect(Collectors.toList());
                    personAddress.setCover(false);
                    for (ShopLocationQueryResponse.ShopInfo shop : distinctShopList) {
                        if (shop.getShopId().equals(westernPrescriptionItem.getMerchantId())) {
                            personAddress.setCover(true);
                            break;
                        }
                    }
                }
            }
        }
        return list;
    }

    public List<PersonAddress> getMyAddressDoctor(Long quoteInterrogation) throws Exception {
        List<PersonAddress> list = personAddressService.list((
                        new LambdaQueryWrapper<PersonAddress>()
                                .eq(PersonAddress::getIsEnabled, true)
                                .eq(PersonAddress::getPersonId, quoteInterrogation)
        ));
        for (PersonAddress personAddress : list) {
            personAddress.setCover(true);
        }
        if (quoteInterrogation == null) {
            return list;
        }
        return list;
    }


    public List<HuameiOrder> huameiOrders() {
        return huameiOrderMapper.huameiOrders();
    }
}
