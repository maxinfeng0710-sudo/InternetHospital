package com.zeroy.huamei.hospital.api.yaoFangWang.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.aop.annotation.SecurityParameter;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import com.zeroy.huamei.hospital.api.common.util.OpenApiAES;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.YaoFangWangPharmaceuticalsDTO;
import com.zeroy.huamei.hospital.api.yaoFangWang.dto.OrderStatusYfwDTO;
import com.zeroy.huamei.hospital.api.yaoFangWang.req.CreateOrderReq;
import com.zeroy.huamei.hospital.api.yaoFangWang.req.GetLogisticTrackReq;
import com.zeroy.huamei.hospital.api.yaoFangWang.req.GetPaymentUrlReq;
import com.zeroy.huamei.hospital.api.yaoFangWang.req.VerifyStoreIsSalesReq;
import com.zeroy.huamei.hospital.api.yaoFangWang.resp.HhzkCommonResponse;
import com.zeroy.huamei.hospital.api.yaoFangWang.resp.LogisticTrackResponse;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.GetLogisticTrackResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.util.HhzkApiClient;
import com.zeroy.huamei.hospital.api.yaoFangWang.util.HhzkMockDataGenerator;
import com.zeroy.huamei.hospital.codex.service.ICodexYaoFangWangService;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.express.service.HuameiExpressDetailServiceImpl;
import com.zeroy.huamei.hospital.express.service.HuameiExpressServiceImpl;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.thirdParty.yifeng.mail.EmailSender;
import com.zeroy.huamei.shop.entity.InvoiceInformation;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.InvoiceInformationService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author qyw
 */
@Api(tags = "药房网API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api/yaofangwang")
@Slf4j
public class YaoFangWangController {

    private final ICodexYaoFangWangService iCodexYaoFangWangService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final IPrescriptionService prescriptionService;
    private final IShopOrderService shopOrderService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final IBusinessSystemClient businessSystemClient;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final InvoiceInformationService invoiceInformationService;
    private final HhzkMockDataGenerator hhzkMockDataGenerator;
    private final HuameiExpressServiceImpl huameiExpressService;
    private final HuameiExpressDetailServiceImpl huameiExpressDetailService;
    private final IFamilyfilesService familyfilesService;
    @Autowired
    private HhzkApiClient hhzkApiClient;

/*    public static void main(String[] args) {
        // 1. 创建药品集合（List 是 Java 中最常用的集合类型）
        List<YaoFangWangPharmaceuticalsDTO> medicineList = new ArrayList<>();

        // 2. 添加第一个药品：感冒灵
        YaoFangWangPharmaceuticalsDTO coldMedicine = new YaoFangWangPharmaceuticalsDTO(
                "123456",
                "A123",
                "感冒灵",
                "对乙酰氨基酚",
                "片剂",
                "10片/盒",
                "片",
                "盒",
                "0",
                "0",
                "1",
                "0",
                "北京制药厂",
                "国药准字Z20210001",
                new BigDecimal(100),
                new BigDecimal("15.50"),
                "口服",
                "一天一次",
                "3",
                "2",
                "0",
                "https://internet-hospital-test.obs.cn-north-4.myhuaweicloud.com/2023/08/21/c654f6f2d08a4a9196919856e74d889413.jpg",
        "1"
        );
        medicineList.add(coldMedicine);

        // 3. 添加第二个药品：阿莫西林胶囊
        YaoFangWangPharmaceuticalsDTO amoxicillin = new YaoFangWangPharmaceuticalsDTO(
                "789012",
                "B456",
                "阿莫西林胶囊",
                "阿莫西林",
                "胶囊剂",
                "20粒/盒",
                "粒",
                "盒",
                "0",
                "0",
                "1",
                "0",
                "上海制药厂",
                "国药准字H20200002",
                new BigDecimal(200),
                new BigDecimal("22.80"),
                "口服",
                "一天三次",
                "2",
                "3",
                "1",
                "https://internet-hospital-test.obs.cn-north-4.myhuaweicloud.com/2023/08/21/2fb577131b134a109f78679eae14d29811.jpeg"

        ,"1");
        medicineList.add(amoxicillin);


        String json= OpenApiAES.encode(JSON.toJSONString(medicineList));
        System.out.printf(json);

    }*/


    public static void main(String[] args) {
        OrderStatusYfwDTO orderStatusYfwDTO = new OrderStatusYfwDTO();
        orderStatusYfwDTO.setOutOrderNo("3007");
        orderStatusYfwDTO.setOrderNo("C2603251453136678");
        orderStatusYfwDTO.setInvoiceUrl("https://hlwyytyy.hmhlwyy.com/2026/03/17/dkjxtq72x82b_1_2_3.pdf,https://hlwyytyy.hmhlwyy.com/2026/03/17/dkjxtq72x82b_1_2_3.pdf");
        String json= OpenApiAES.encode(JSON.toJSONString(orderStatusYfwDTO));
        System.out.printf(json);

    }
    /**
     * 药品数据同步
     */
    @RpcLog("药品数据同步")
    @PostMapping("/pharmacyNetworkDrugDataSync")
    public Result<?> pharmacyNetworkDrugDataSync(@RequestBody String requestData) {
        log.info("药房网数据-------------------------");
        JSONObject jsonObject = JSON.parseObject(requestData);
        String encryptedData = jsonObject.getString("data");
        if (encryptedData != null) {
            encryptedData = encryptedData.trim().replaceAll("^\"|\"$", "");
        }
        String decryptedData = OpenApiAES.decode(encryptedData);
        try {
            iCodexYaoFangWangService.interviewData(decryptedData);
            return Result.ok("同步成功");
        }catch (Exception e){
            log.error(e.getMessage());
            return Result.error("同步失败");
        }
    }

    /**
     * 订单状态推送
     */
    @SecurityParameter
    @RpcLog("订单状态推送")
    @PostMapping("/pushOrderStatus")
    public ApiResult pushOrderStatus(@RequestBody OrderStatusYfwDTO orderStatusDTO) throws IOException, ParseException {
        log.info("订单状态推送-------------------------");
        log.info("orderStatusDTO：{}", orderStatusDTO);
        String json= OpenApiAES.decode(orderStatusDTO.getData());
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        OrderStatusYfwDTO dto =  objectMapper.readValue(
                json, new TypeReference<OrderStatusYfwDTO>() {}
        );
        log.info("orderStatusDTO：{}", dto);
        /**处方**/
        HuameiOrder order = huameiOrderService.getOne(new LambdaQueryWrapper<HuameiOrder>().eq(HuameiOrder::getOutTradeNo, dto.getOrderNo()));
        if(order != null) {
            Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
            if (dto.getStatus() == ConstantUtil.ORDER_STATUS_REFUND ) {
                prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
                prescription.setRefundRemark(dto.getRemark());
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
            } else if(dto.getStatus() == ConstantUtil.ORDER_STATUS_PAID){
                //微信支付
                if(order.getStatus() != ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID){
                    log.info("进入微信支付药房网处方：{}",dto.getOrderNo());
                    iCodexYaoFangWangService.prescriptionPayNotify(dto.getOrderNo());
                }
            } else if (dto.getStatus() == ConstantUtil.EXPRESS_STATUS_DISPENSING) {
                //物流轨迹
                if (ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST != prescription.getExpressStatus()) {
                    prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING);
                    prescriptionService.updateById(prescription);
                } else {
                    log.info("只记录订单轨迹信息！");
                }
            } else if (dto.getStatus() == ConstantUtil.EXPRESS_STATUS_SEND_POST) {
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST);
                prescriptionService.updateById(prescription);
            } else if (dto.getStatus() == ConstantUtil.EXPRESS_STATUS_WAITING) {
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);
                prescriptionService.updateById(prescription);
            } else if (dto.getStatus() == ConstantUtil.EXPRESS_STATUS_SEND_BACK) {
                /**特殊处理--退款逻辑**/
                prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_BACK);
                prescriptionService.updateById(prescription);
            }
            //同步物流信息
            this.insertTraceData(order,prescription.getInterrogationId(),1);
        } else {
            /**商城**/
            ShopOrder shopOrder = shopOrderService.getOne(new LambdaQueryWrapper<ShopOrder>().eq(ShopOrder::getOutTradeNo, dto.getOrderNo()));
            if (dto.getStatus() == ShopOrder.ORDER_STATUS_REFUND) {
                shopOrder.setRefundRemark(dto.getRemark());
                shopOrder.setStatus(ShopOrder.STATUS_REFUND);
                shopOrderService.updateById(shopOrder);
            } else if(dto.getStatus() == ShopOrder.ORDER_STATUS_PAID){
                //微信支付
                if(shopOrder.getStatus() !=  ShopOrder.STATUS_PAID) {
                    log.info("进入微信支付药房网商城：{}", dto.getOrderNo());
                    shopOrderService.shopYaoFangPayNotify(dto.getOrderNo());
                }
            } else if (dto.getStatus() == ShopOrder.EXPRESS_STATUS_DISPENSING) {
                //物流轨迹
                if (shopOrder.getDeliveryStatus() != ShopOrder.DELIVERY_STATUS_SEND_POST) {
                    shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_DISPENSING);
                    shopOrderService.updateById(shopOrder);
                } else {
                    log.info("只记录订单轨迹信息！");
                }
            } else if (dto.getStatus() == ShopOrder.EXPRESS_STATUS_SEND_POST) {
                shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_SEND_POST);
                shopOrder.setFinishTime(new Date());
                shopOrderService.updateById(shopOrder);
            } else if (dto.getStatus() == ShopOrder.EXPRESS_STATUS_WAITING) {
                shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_WAITING);
                shopOrderService.updateById(shopOrder);
            } else if (dto.getStatus() == ShopOrder.EXPRESS_STATUS_SEND_BACK) {
                shopOrder.setDeliveryStatus(ShopOrder.DELIVERY_STATUS_SEND_BACK);
                shopOrderService.updateById(shopOrder);
            }
            // 查询物流信息
            this.insertTraceData(shopOrder,2);
        }
        return ApiResult.success();
    }


/*    public static void main(String[] args) {
        OrderStatusYfwDTO orderStatusYfwDTO = new OrderStatusYfwDTO();
        orderStatusYfwDTO.setOutOrderNo("PARTNER_20260317001");
        orderStatusYfwDTO.setOrderNo("YFW_2026031700002");
        orderStatusYfwDTO.setInvoiceUrl("https://hlwyytyy.hmhlwyy.com/2026/03/17/dkjxtq72x82b_1_2_3.pdf,https://hlwyytyy.hmhlwyy.com/2026/03/17/dkjxtq72x82b_1_2_3.pdf");
        String json= OpenApiAES.encode(JSON.toJSONString(orderStatusYfwDTO));
        System.out.printf(json);

    }*/
    /**
     * 推送发票消息
     */
    @SecurityParameter
    @RpcLog("推送发票消息")
    @PostMapping("/invoiceMessage")
    public ApiResult invoiceMessage(@RequestBody OrderStatusYfwDTO orderStatusYfwDTO) throws IOException {
        log.info("推送发票消息-------------------------");
        log.info("invoiceMessage：{}", orderStatusYfwDTO);
        String json= OpenApiAES.decode(orderStatusYfwDTO.getData());
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        OrderStatusYfwDTO dto =  objectMapper.readValue(
                json, new TypeReference<OrderStatusYfwDTO>() {}
        );
        log.info("invoiceMessage：{}", dto);
        /**处方**/
        HuameiOrder order = huameiOrderService.getOne(new LambdaQueryWrapper<HuameiOrder>().eq(HuameiOrder::getOutTradeNo, dto.getOrderNo()));
        InvoiceInformation invoiceInformation;
        if(order != null) {
            invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                    .eq(InvoiceInformation::getHuameiOrderId,order.getId()));
            if(invoiceInformation != null){
                invoiceInformation.setInvoiceUrl(dto.getInvoiceUrl());
                invoiceInformationService.updateById(invoiceInformation);
                if(StringUtils.isNoneBlank(invoiceInformation.getEmail())){
                    String email = invoiceInformation.getInvoiceUrl();
                    String[] emails = email.split(",");
                    for (String email1 : emails) {
                        EmailSender.sendHtmlMailYaoFangWang(invoiceInformation.getEmail(),email1);
                    }
                }
            }
        } else {
            /**商城**/
            ShopOrder shopOrder = shopOrderService.getOne(new LambdaQueryWrapper<ShopOrder>().eq(ShopOrder::getOutTradeNo, dto.getOrderNo()));
            invoiceInformation = invoiceInformationService.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                    .eq(InvoiceInformation::getHuameiOrderId,shopOrder.getId()));
            if(invoiceInformation != null){
                invoiceInformation.setInvoiceUrl(dto.getInvoiceUrl());
                invoiceInformationService.updateById(invoiceInformation);
                if(StringUtils.isNoneBlank(invoiceInformation.getEmail())){
                    String email = invoiceInformation.getInvoiceUrl();
                    String[] emails = email.split(",");
                    for (String email1 : emails) {
                        EmailSender.sendHtmlMailYaoFangWang(invoiceInformation.getEmail(),email1);
                    }
                }
            }
        }
        return ApiResult.success();
    }



    //商城
    public void insertTraceData( ShopOrder order,Integer type) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String orderId = String.valueOf(order.getId());
        HhzkCommonResponse<GetLogisticTrackResult> response = hhzkMockDataGenerator.generateGetLogisticTrackData(order.getOutTradeNo(), String.valueOf(order.getPersonId()));
        log.info("商城网订单商城物流逻辑封装参数：{}", response);
        if(response.getCode() == 1) {

            HuameiExpress huameiExpress = huameiExpressService.getOne(new LambdaQueryWrapper<HuameiExpress>()
                    .eq(HuameiExpress::getOrderId, orderId)
                    .eq(HuameiExpress::getDeliveryWaybillCode, response.getResult().getShipping_code()));
            if (huameiExpress == null) {
                huameiExpress = new HuameiExpress();
                huameiExpress.setOrderId(orderId);
                huameiExpress.setDeliveryWaybillCode(response.getResult().getShipping_code());
                huameiExpress.setDelivery(response.getResult().getShipping_send());
                huameiExpress.setSource(type);
            } else {
                huameiExpress.setOrderId(orderId);
                huameiExpress.setDeliveryWaybillCode(response.getResult().getShipping_code());
                huameiExpress.setDelivery(response.getResult().getShipping_send());
                huameiExpress.setSource(type);
            }
            huameiExpressService.saveOrUpdate(huameiExpress);
            huameiExpressDetailService.remove(new LambdaQueryWrapper<HuameiExpressDetail>()
                    .eq(HuameiExpressDetail::getOrderId, orderId)
                    .eq(HuameiExpressDetail::getWaybillCode, response.getResult().getShipping_code()));
            List<GetLogisticTrackResult.TraceDataDTO> traceDatas = response.getResult().getTrace_data();
            for (GetLogisticTrackResult.TraceDataDTO traceData : traceDatas) {
                HuameiExpressDetail huameiExpressDetail = new HuameiExpressDetail();
                huameiExpressDetail.setOperationRemark(traceData.getDescription());
                Date date = sdf.parse(traceData.getOperate_time());
                huameiExpressDetail.setOperationTime(date);
                huameiExpressDetail.setOrderId(orderId);
                huameiExpressDetail.setOperationTitle(traceData.getType());
                huameiExpressDetail.setCategoryName(traceData.getType());
                huameiExpressDetail.setWaybillCode(response.getResult().getShipping_code());
                huameiExpressDetailService.save(huameiExpressDetail);
            }
        }
    }

    //处方
    public void insertTraceData(HuameiOrder order,Long interrogationId, Integer type) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        QuoteInterrogation interrogation = quoteInterrogationService.getById(interrogationId);
        Familyfiles familyfiles = familyfilesService.getById(interrogation.getFamilyfilesId());
        HhzkCommonResponse<GetLogisticTrackResult> response = hhzkMockDataGenerator.generateGetLogisticTrackData(order.getOutTradeNo(), String.valueOf(familyfiles.getPersonId()));
        log.info("商城网订单执行处方物流逻辑封装参数：{}", response);
        if(response.getCode() == 1) {
            log.info("订单号：" + response.getResult().getOrder_no());
            log.info("第一条轨迹：" + response.getResult().getTrace_data().get(0).getDescription());
            HuameiExpress huameiExpress = huameiExpressService.getOne(new LambdaQueryWrapper<HuameiExpress>()
                    .eq(HuameiExpress::getOrderId, order.getId())
                    .eq(HuameiExpress::getDeliveryWaybillCode, response.getResult().getShipping_code()));
            if (huameiExpress == null) {
                huameiExpress = new HuameiExpress();
                huameiExpress.setOrderId(String.valueOf(order.getId()));
                huameiExpress.setDeliveryWaybillCode(response.getResult().getShipping_code());
                huameiExpress.setDelivery(response.getResult().getShipping_send());
                huameiExpress.setSource(type);
            } else {
                huameiExpress.setOrderId(String.valueOf(order.getId()));
                huameiExpress.setDeliveryWaybillCode(response.getResult().getShipping_code());
                huameiExpress.setDelivery(response.getResult().getShipping_send());
                huameiExpress.setSource(type);
            }
            huameiExpressService.saveOrUpdate(huameiExpress);
            huameiExpressDetailService.remove(new LambdaQueryWrapper<HuameiExpressDetail>()
                    .eq(HuameiExpressDetail::getOrderId, order.getId())
                    .eq(HuameiExpressDetail::getWaybillCode, response.getResult().getShipping_code()));
            List<GetLogisticTrackResult.TraceDataDTO> traceDatas = response.getResult().getTrace_data();
            for (GetLogisticTrackResult.TraceDataDTO traceData : traceDatas) {
                HuameiExpressDetail huameiExpressDetail = new HuameiExpressDetail();
                huameiExpressDetail.setOperationRemark(traceData.getDescription());
                Date date = sdf.parse(traceData.getOperate_time());
                huameiExpressDetail.setOperationTime(date);
                huameiExpressDetail.setOrderId(String.valueOf(order.getId()));
                huameiExpressDetail.setOperationTitle(traceData.getType());
                huameiExpressDetail.setCategoryName(traceData.getType());
                huameiExpressDetail.setWaybillCode(response.getResult().getShipping_code());
                huameiExpressDetailService.save(huameiExpressDetail);
            }
        }
    }

    @SecurityParameter
    @PostMapping("/testXiaDan")
    public String testXiaDan(@RequestBody String jsonStr) throws IOException {
        // JSON转实体类（核心代码）
        VerifyStoreIsSalesReq orderRequest = JSON.parseObject(jsonStr, VerifyStoreIsSalesReq.class);
        return JSON.toJSONString(hhzkApiClient.getLogistics(orderRequest));
    }


}
