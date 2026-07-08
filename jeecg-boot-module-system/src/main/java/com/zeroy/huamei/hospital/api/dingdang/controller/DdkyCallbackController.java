package com.zeroy.huamei.hospital.api.dingdang.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.aop.annotation.SecurityParameter;
import com.zeroy.huamei.hospital.api.dingdang.param.DdkyOrderParam;
import com.zeroy.huamei.hospital.api.dingdang.param.DeliveryInfo;
import com.zeroy.huamei.hospital.api.dingdang.param.InvoiceSyncParam;
import com.zeroy.huamei.hospital.api.dingdang.param.LogisticsPushDTO;
import com.zeroy.huamei.hospital.api.dingdang.result.ApiResult;
import com.zeroy.huamei.hospital.api.dingdang.util.DdkySignUtil;
import com.zeroy.huamei.hospital.codex.service.ICodexDingDangService;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.express.service.HuameiExpressDetailServiceImpl;
import com.zeroy.huamei.hospital.express.service.HuameiExpressServiceImpl;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.dingdang.config.DdkyOpenApiConfig;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;
import com.zeroy.huamei.hospital.thirdParty.dingdang.service.DingDangShopService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.mail.EmailSender;
import com.zeroy.huamei.shop.entity.InvoiceInformation;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IOrderGoodsService;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.InvoiceInformationService;
import io.swagger.annotations.Api;
import jodd.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Api(tags = "叮当API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api/callback")
@Slf4j
public class DdkyCallbackController {

    private DdkyOpenApiConfig ddkyOpenApiConfig;
    private final IShopOrderService shopOrderService;
    private final ICodexDingDangService iCodexDingDangService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final IPrescriptionService prescriptionService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IBusinessSystemClient businessSystemClient;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final HuameiExpressServiceImpl huameiExpressService;
    private final HuameiExpressDetailServiceImpl huameiExpressDetailService;
    private final InvoiceInformationService invoiceInformationService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final DingDangShopService dingDangShopService;
    private final IOrderGoodsService  orderGoodsService;
    /**
     * 叮当订单状态回调接口
     * POST application/x-www-form-urlencoded
     */
    @SecurityParameter
    @RpcLog("叮当订单状态回调接口")
    @PostMapping("/callbackOrderStatus")
    public ApiResult callback(
            @RequestParam("appId") String appId,
            @RequestParam(value = "cmd", required = false) String cmd,
            @RequestParam("timestamp") Long timestamp,
            @RequestParam("paramJson") String paramJson,
            @RequestParam("sign") String sign) {
        try {
            // ====================== 1. 基础校验 ======================
            if (!ddkyOpenApiConfig.getAppId().equals(appId)) {
                return ApiResult.fail("appId 不合法");
            }
            if (!StringUtils.hasText(paramJson)) {
                return ApiResult.fail("paramJson 不能为空");
            }
            // ====================== 2. 签名校验（关键） ======================
            boolean signValid = DdkySignUtil.verifySign(
                    appId, cmd, paramJson, timestamp, "1.0", ddkyOpenApiConfig.getAppSecret(), sign
            );
            if (!signValid) {
                return ApiResult.fail("签名校验失败");
            }
            // ====================== 3. 解析业务参数 ======================
            DdkyOrderParam orderParam = JSON.parseObject(paramJson, DdkyOrderParam.class);
            if (!StringUtils.hasText(orderParam.getThirdOrderId())) {
                return ApiResult.fail("三方订单ID不能为空");
            }
            if (orderParam.getOrderStatus() == null) {
                return ApiResult.fail("订单状态不能为空");
            }
            // ====================== 4. 执行业务逻辑 ======================
            // 在这里处理你的订单状态更新逻辑
            订单状态明细如下:
            //2,"已支付"
            //3,"配送中"
            //4,"妥投"
            //6,"取消"
            //7,"退款"
            //8,"药店配货中"
            //9,"已审核"
            log.info( "收到叮当订单回调：");
            log.info( "三方订单号：" + orderParam.getThirdOrderId());
            log.info( "订单状态：" + orderParam.getOrderStatus());
            log.info( "配送员：" + orderParam.getCourierName());
            log.info( "物流单号：" + orderParam.getCarriageNo());
            log.info( "配送员：" + orderParam.getCourierMobile());
            log.info( "物流单号：" + orderParam.getLogisticsName());
            log.info( "o2o配送轨迹:" + orderParam.getDeliverLocationUrl());
            // ====================== 5. 返回成功 ======================
            /**处方**/
            HuameiOrder order = huameiOrderService.getOne(new LambdaQueryWrapper<HuameiOrder>().eq(HuameiOrder::getId, orderParam.getThirdOrderId()));
            if(order != null) {
                Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = westernPrescriptionItemService.getByPrescriptionId(order.getPrescriptionId());
                DingDangShop dingDangShop = dingDangShopService.getByShopId(westernPrescriptionItemVOS.get(0).getMerchantId());
                if (orderParam.getOrderStatus() == 7) {
                    prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
                    prescriptionService.updateById(prescription);
                    order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
                    huameiOrderService.updateById(order);
                    QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
                    if(interrogation != null) {
                        String source = interrogation.getSource();
                        Integer quanyiId = order.getDiscountId();
                        if (pharmacyChannelConfigService.getByChannelBoolean(source)) {
                            if (quanyiId != null) {
                                businessSystemClient.returnOfRights(quanyiId);
                            }
                        }
                    }
                } if (orderParam.getOrderStatus() == 6) {
                    prescription.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_EXPIRE);
                    prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_FOUR);
                    prescriptionService.updateById(prescription);
                    order.setStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_FOUR);
                    huameiOrderService.updateById(order);
                    QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
                    if(interrogation != null) {
                        String source = interrogation.getSource();
                        Integer quanyiId = order.getDiscountId();
                        if (pharmacyChannelConfigService.getByChannelBoolean(source)) {
                            if (quanyiId != null) {
                                businessSystemClient.returnOfRights(quanyiId);
                            }
                        }
                    }
                } else if(orderParam.getOrderStatus() == 2){
                    //微信支付
                    if(order.getStatus() != ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID){
                        log.info("进入微信支付叮当处方：{}",orderParam.getThirdOrderId());
                        iCodexDingDangService.prescriptionPayNotify(orderParam.getThirdOrderId());
                    }
                } else if (orderParam.getOrderStatus() == 3) {
                    //物流轨迹
                    if (ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST != prescription.getExpressStatus()) {
                        prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING);
                        prescriptionService.updateById(prescription);
                    } else {
                        log.info("只记录订单轨迹信息！");
                    }
                    if(dingDangShop.getShopType().equals("1")) {
                        this.insertTraceData(String.valueOf(order.getId()), 2, orderParam, "配送中");
                    }
                } else if (orderParam.getOrderStatus() == 4) {
                    prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST);
                    prescriptionService.updateById(prescription);
                    if(dingDangShop.getShopType().equals("1")) {
                        this.insertTraceData(String.valueOf(order.getId()), 2, orderParam, "妥投");
                    }
                }

            } else {
                /**商城**/
                ShopOrder shopOrder = shopOrderService.getOne(new LambdaQueryWrapper<ShopOrder>().eq(ShopOrder::getId, orderParam.getThirdOrderId()));
                List<OrderGoods> orderGoods = orderGoodsService.listByOrderId(shopOrder.getId());
                DingDangShop dingDangShop = dingDangShopService.getByShopId(Long.valueOf(orderGoods.get(0).getMerchantId()));
                if (orderParam.getOrderStatus() == 7) {
                    shopOrder.setStatus(ShopOrder.STATUS_REFUND);
                    shopOrderService.updateById(shopOrder);
                    String source = shopOrder.getSource();
                    Integer quanyiId = shopOrder.getDiscountId();
                    if (pharmacyChannelConfigService.getByChannelBoolean(source)) {
                        if(quanyiId != null) {
                            businessSystemClient.returnOfRights(quanyiId);
                        }
                    }
                } else if (orderParam.getOrderStatus() == 6) {
                    shopOrder.setStatus(ShopOrder.STATUS_EXPIRE);
                    shopOrderService.updateById(shopOrder);
                    Integer quanyiId = shopOrder.getDiscountId();
                    String source = shopOrder.getSource();
                    if (pharmacyChannelConfigService.getByChannelBoolean(source)) {
                        if(quanyiId != null) {
                            businessSystemClient.returnOfRights(quanyiId);
                        }
                    }
                }  else if(orderParam.getOrderStatus() == 2){
                    //微信支付
                    if(shopOrder.getStatus() !=  ShopOrder.STATUS_PAID) {
                        log.info("进入微信支付叮当商城：{}", orderParam.getThirdOrderId());
                        shopOrderService.shopDingDangPayNotify(orderParam.getThirdOrderId());
                    }
                } else if (orderParam.getOrderStatus() == 3) {
                    //物流轨迹
                    if (shopOrder.getDeliveryStatus() != ShopOrder.DELIVERY_STATUS_SEND_POST) {
                        shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_DISPENSING);
                        shopOrder.setFinishTime(new Date());
                        shopOrderService.updateById(shopOrder);
                    } else {
                        log.info("只记录订单轨迹信息！");
                    }
                    if(dingDangShop.getShopType().equals("1")) {
                        this.insertTraceData(String.valueOf(shopOrder.getId()), 2, orderParam, "配送中");
                    }
                } else if (orderParam.getOrderStatus() == 4) {
                    shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_SEND_POST);
                    shopOrderService.updateById(shopOrder);
                    // 查询物流信息
                    if(dingDangShop.getShopType().equals("1")) {
                        this.insertTraceData(String.valueOf(shopOrder.getId()), 2, orderParam, "妥投");
                    }
                }
            }
            return ApiResult.success();
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResult.fail("系统异常：" + e.getMessage());
        }
    }

    /**
     * 三方批量推送B2C物流信息
     */
    @SecurityParameter
    @RpcLog("三方B2C物流信息批量推送接口")
    @PostMapping("/pushLogistics")
    public ApiResult pushLogistics(
            @RequestParam("appId") String appId,
            @RequestParam(value = "cmd", required = false) String cmd,
            @RequestParam("timestamp") Long timestamp,
            @RequestParam("paramJson") String paramJson,
            @RequestParam("sign") String sign) {
        try {
            // ====================== 1. 基础校验 ======================
            if (!ddkyOpenApiConfig.getAppId().equals(appId)) {
                return ApiResult.fail("appId 不合法");
            }
            if (!StringUtils.hasText(paramJson)) {
                return ApiResult.fail("paramJson 不能为空");
            }

            // ====================== 2. 签名校验 ======================
            boolean signValid = DdkySignUtil.verifySign(
                    appId, cmd, paramJson, timestamp, "1.0", ddkyOpenApiConfig.getAppSecret(), sign
            );
            if (!signValid) {
                return ApiResult.fail("签名校验失败");
            }

            // ====================== 3. 解析批量物流参数 ======================
            List<LogisticsPushDTO> logisticsList = JSON.parseArray(paramJson, LogisticsPushDTO.class);
            if (logisticsList == null || logisticsList.isEmpty()) {
                return ApiResult.fail("物流信息列表不能为空");
            }
            log.info("接收三方批量物流推送，总订单数：{}", logisticsList.size());

            // ====================== 4. 逐条处理物流信息 ======================
            for (LogisticsPushDTO logistics : logisticsList) {
                // 非空校验
                if (StringUtils.isEmpty(logistics.getOrderId())) {
                    log.error("订单ID为空，跳过该条物流信息");
                    continue;
                }
                if (StringUtils.isEmpty(logistics.getLogisticsNo())) {
                    log.error("物流单号为空，跳过该条物流信息，订单号：{}", logistics.getOrderId());
                    continue;
                }
                if (logistics.getDeliveryInfos() == null || logistics.getDeliveryInfos().isEmpty()) {
                    log.error("物流明细为空，跳过该条物流信息，订单号：{}", logistics.getOrderId());
                    continue;
                }
                // 打印日志
                log.info("==================== 处理物流信息 ====================");
                log.info("三方订单号：{}", logistics.getOrderId());
                log.info("物流单号：{}", logistics.getLogisticsNo());
                log.info("物流商：{}", logistics.getDeliveryName());
                log.info("物流轨迹条数：{}", logistics.getDeliveryInfos().size());
                // ====================== 5. 查询订单 ======================
                HuameiOrder huameiOrder = huameiOrderService.getById(logistics.getOrderId());
                if(huameiOrder != null) {
                    insertTraceData(String.valueOf(huameiOrder.getId()), 1,logistics);
                } else {
                    ShopOrder shopOrder = shopOrderService.getById(logistics.getOrderId());
                    if(shopOrder != null) {
                        insertTraceData(String.valueOf(shopOrder.getId()), 1, logistics);
                    }
                }
            }
            // ====================== 8. 返回成功 ======================
            return ApiResult.success();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("三方物流推送接口系统异常：{}", e.getMessage());
            return ApiResult.fail("系统异常：" + e.getMessage());
        }
    }


    /**
     * 发票信息同步回调接口
     */
    @SecurityParameter
    @RpcLog("叮当订单发票信息同步接口")
    @PostMapping("/syncInvoiceInfo")
    public ApiResult syncInvoiceInfo(
            @RequestParam("appId") String appId,
            @RequestParam(value = "cmd", required = false) String cmd,
            @RequestParam("timestamp") Long timestamp,
            @RequestParam("paramJson") String paramJson,
            @RequestParam("sign") String sign) {
        try {
            // ====================== 1. 基础校验 ======================
            if (!ddkyOpenApiConfig.getAppId().equals(appId)) {
                return ApiResult.fail("appId 不合法");
            }
            if (!StringUtils.hasText(paramJson)) {
                return ApiResult.fail("paramJson 不能为空");
            }
            // ====================== 2. 签名校验 ======================
            boolean signValid = DdkySignUtil.verifySign(
                    appId, cmd, paramJson, timestamp, "1.0", ddkyOpenApiConfig.getAppSecret(), sign
            );
            if (!signValid) {
                return ApiResult.fail("签名校验失败");
            }
            // ====================== 3. 解析业务参数 ======================
            InvoiceSyncParam invoiceParam = JSON.parseObject(paramJson, InvoiceSyncParam.class);
            if (!StringUtils.hasText(invoiceParam.getThirdOrderId())) {
                return ApiResult.fail("三方订单ID不能为空");
            }
            if (!StringUtils.hasText(invoiceParam.getDdOrderId())) {
                return ApiResult.fail("叮当订单ID不能为空");
            }
            if (!StringUtils.hasText(invoiceParam.getInvoiceUrl())) {
                return ApiResult.fail("发票二维码URL不能为空");
            }
            if (!StringUtils.hasText(invoiceParam.getInvoiceNo())) {
                return ApiResult.fail("发票号不能为空");
            }
            if (!StringUtils.hasText(invoiceParam.getInvoiceCode())) {
                return ApiResult.fail("发票代码不能为空");
            }
            if (!StringUtils.hasText(invoiceParam.getInvoiceDate())) {
                return ApiResult.fail("发票日期不能为空");
            }
            if (!StringUtils.hasText(invoiceParam.getTaxAmount())) {
                return ApiResult.fail("发票金额不能为空");
            }
            // ====================== 4. 打印回调日志 ======================
            log.info("==================== 收到订单发票同步信息 ====================");
            log.info("三方订单号：{}", invoiceParam.getThirdOrderId());
            log.info("叮当订单号：{}", invoiceParam.getDdOrderId());
            log.info("发票号码：{}", invoiceParam.getInvoiceNo());
            log.info("发票代码：{}", invoiceParam.getInvoiceCode());
            log.info("开票日期：{}", invoiceParam.getInvoiceDate());
            log.info("发票金额：{}", invoiceParam.getTaxAmount());
            log.info("发票二维码URL：{}", invoiceParam.getInvoiceUrl());
            log.info("发票下载地址：{}", invoiceParam.getDownloadUrl());
            // ====================== 5. 保存发票信息 ======================
            /**处方**/
            HuameiOrder order = huameiOrderService.getById(invoiceParam.getThirdOrderId());
            InvoiceInformation invoiceInformation;
            if(order != null) {
                invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                        .eq(InvoiceInformation::getHuameiOrderId,order.getId()));
                if(invoiceInformation != null){
                    invoiceInformation.setInvoiceUrl(invoiceParam.getInvoiceUrl());
                    invoiceInformationService.updateById(invoiceInformation);
                    if(!StringUtils.isEmpty(invoiceInformation.getEmail())){
                        String email = invoiceInformation.getInvoiceUrl();
                        String[] emails = email.split(",");
                        for (String email1 : emails) {
                            EmailSender.sendHtmlMail(invoiceInformation.getEmail(),email1);
                        }
                    }
                }
            } else {
                /**商城**/
                ShopOrder shopOrder = shopOrderService.getById(invoiceParam.getThirdOrderId());
                invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                        .eq(InvoiceInformation::getHuameiOrderId,shopOrder.getId()));
                if(invoiceInformation != null){
                    invoiceInformation.setInvoiceUrl(invoiceParam.getInvoiceUrl());
                    invoiceInformationService.updateById(invoiceInformation);
                    if(!StringUtils.isEmpty(invoiceInformation.getEmail())){
                        String email = invoiceInformation.getInvoiceUrl();
                        String[] emails = email.split(",");
                        for (String email1 : emails) {
                            EmailSender.sendHtmlMail(invoiceInformation.getEmail(),email1);
                        }
                    }
                }
            }
            return ApiResult.success();
        } catch (Exception e) {
            e.printStackTrace();
            log.error("发票信息同步接口系统异常：{}", e.getMessage());
            return ApiResult.fail("系统异常：" + e.getMessage());
        }
    }

    //商城
    public void insertTraceData( String orderId,Integer type,DdkyOrderParam orderParam,String remark){
        HuameiExpress huameiExpress = huameiExpressService.getOne(new LambdaQueryWrapper<HuameiExpress>()
                .eq(HuameiExpress::getOrderId, orderId));
        if (huameiExpress == null) {
            String deliveryWaybillCode = null;
            if (StringUtil.isNotBlank(orderParam.getCarriageNo())) {
                deliveryWaybillCode = orderParam.getCarriageNo();
            } else if (StringUtil.isNotBlank(orderParam.getCourierName())) {
                deliveryWaybillCode = orderParam.getCourierName();
            } else if (StringUtil.isNotBlank(orderParam.getCourierMobile())) {
                deliveryWaybillCode = orderParam.getCourierMobile();
            } else if (StringUtil.isNotBlank(orderParam.getLogisticsName())) {
                deliveryWaybillCode = orderParam.getLogisticsName();
            }
            huameiExpress = new HuameiExpress();
            huameiExpress.setOrderId(orderId);
            huameiExpress.setDeliveryWaybillCode(deliveryWaybillCode);
            huameiExpress.setDelivery(orderParam.getCourierMobile());
            huameiExpress.setSource(type);
            huameiExpress.setDeliverLocationUrl(orderParam.getDeliverLocationUrl());
        } else {
            huameiExpress.setOrderId(orderId);
            huameiExpress.setSource(type);
        }
        huameiExpressService.saveOrUpdate(huameiExpress);
        HuameiExpressDetail huameiExpressDetail = new HuameiExpressDetail();
        huameiExpressDetail.setOperationTime(new Date());
        huameiExpressDetail.setOrderId(orderId);
        huameiExpressDetail.setOperationTitle(remark);
        huameiExpressDetail.setOperationRemark(remark);
        huameiExpressDetail.setCategoryName(remark);
        huameiExpressDetail.setWaybillCode(huameiExpress.getDeliveryWaybillCode());
        huameiExpressDetailService.save(huameiExpressDetail);
    }
    //处方
    public void insertTraceData(String orderId ,Integer type,LogisticsPushDTO logistics) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
         HuameiExpress huameiExpress = huameiExpressService.getOne(new LambdaQueryWrapper<HuameiExpress>()
                 .eq(HuameiExpress::getOrderId, orderId));
         if (huameiExpress == null) {
             huameiExpress = new HuameiExpress();
             huameiExpress.setOrderId(String.valueOf(orderId));
             huameiExpress.setDeliveryWaybillCode(logistics.getLogisticsNo());
             huameiExpress.setDelivery(logistics.getDeliveryName());
             huameiExpress.setSource(type);
         } else {
             huameiExpress.setOrderId(String.valueOf(orderId));
             huameiExpress.setSource(type);
         }
         huameiExpressService.saveOrUpdate(huameiExpress);
         huameiExpressDetailService.remove(new LambdaQueryWrapper<HuameiExpressDetail>()
                 .eq(HuameiExpressDetail::getOrderId, orderId)
                 .eq(HuameiExpressDetail::getWaybillCode,logistics.getLogisticsNo()));
        List<DeliveryInfo> deliveryInfos = logistics.getDeliveryInfos();
         for (DeliveryInfo deliveryInfo : deliveryInfos) {
             HuameiExpressDetail huameiExpressDetail = new HuameiExpressDetail();
             huameiExpressDetail.setOperationRemark(deliveryInfo.getContext());
             Date date = sdf.parse(deliveryInfo.getFtime());
             huameiExpressDetail.setOperationTime(date);
             huameiExpressDetail.setOrderId(String.valueOf(orderId));
             huameiExpressDetail.setOperationTitle(deliveryInfo.getContext());
             huameiExpressDetail.setCategoryName(deliveryInfo.getContext());
             huameiExpressDetail.setWaybillCode(logistics.getLogisticsNo());
             huameiExpressDetailService.save(huameiExpressDetail);
         }

    }
}
