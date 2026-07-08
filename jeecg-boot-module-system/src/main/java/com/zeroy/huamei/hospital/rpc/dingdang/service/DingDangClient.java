package com.zeroy.huamei.hospital.rpc.dingdang.service;

import com.zeroy.huamei.common.BaiduApiUtil;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.codex.entity.CodexDingDang;
import com.zeroy.huamei.hospital.codex.mapper.CodexDingDangMapper;
import com.zeroy.huamei.hospital.doctor.service.MedicinalService;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.OrderCancelRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.OrderPushRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.DdkyBaseResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductListQueryResponse;
import com.zeroy.huamei.shop.entity.InvoiceInformation;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DingDangClient {

    private final DdkyShopApiService ddkyShopApiService;
    private final CodexDingDangMapper codexDingDangMapper;
    private final MedicinalService medicinalService;


    /**
     * 订单下行 - 创建订单
     * @Param prescription 处方数据
     * @Param personAddress 收货人地址
     * @Param westernPrescriptionItemVOS 商品信息
     * @Param order 订单表信息
     * @Param familyfiles 问诊人明细
     * @Param zeroyDoctor 医生信息明细
     * @Param medicalRecord 门诊病历
     * @Param invoiceInformation 发票信息
     */
    public DdkyBaseResponse<Long> orderServicSave(OrderAddress orderAddress,
                                  List<OrderGoods> orderGoods,
                                  ShopOrder order,
                                  InvoiceInformation invoiceInformation,
                                  CodexDingDang codexDingDang
                                      ) throws Exception {
        BaiduApiUtil.BaiduAddressVO baiduAddressVO= BaiduApiUtil.regeo(orderAddress.getLat(),orderAddress.getLng());
        orderAddress.setLat(String.valueOf(baiduAddressVO.getLat()));
        orderAddress.setLng(String.valueOf(baiduAddressVO.getLng()));
        String location = TencentApiUtil.addressProvince(orderAddress.getLng(), orderAddress.getLat());
        List<OrderPushRequest.OrderItem> thirdpartyOrderItems =new ArrayList<>();
        //商品原总价 = 根据商品价格 * 购买数量
        BigDecimal originalTotalPrice = BigDecimal.ZERO;
        for(OrderGoods orderGood : orderGoods){
            CodexDingDang cidex = codexDingDangMapper.getAllInfoById(orderGood.getBizId());
            ShopProductListQueryResponse.ProductInfo productInfo = medicinalService.calcDingDangPriceSkuIdrealTime(cidex.getCode(), Long.valueOf(orderGood.getMerchantId()));
            cidex.setPrice(new BigDecimal(productInfo.getPrice())
                    .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP));
            log.info("京东价格更新：{},{}",productInfo.getSkuId(),productInfo.getPrice());
            // 单个商品原价：单价 * 数量
            BigDecimal singleGoodsPrice = cidex.getPrice().multiply(new BigDecimal(orderGood.getGoodsCount()));
            // 累加到总原价
            originalTotalPrice = originalTotalPrice.add(singleGoodsPrice);
            OrderPushRequest.OrderItem orderItem = new OrderPushRequest.OrderItem().builder()
                    .price((cidex.getPrice().multiply(BigDecimal.valueOf(100)).intValue()))//商品价格
                    .skuId(Long.valueOf(cidex.getCode()))//	skuId
                    .quantity(orderGood.getGoodsCount())//	购买数量
                    .build();
            thirdpartyOrderItems.add(orderItem);
        }
        //商品原总价
        BigDecimal totalPay = originalTotalPrice.add(order.getExpressAmount()).add(order.getExpressDiscount());
        //优惠金额
        BigDecimal youhui = totalPay.subtract(order.getTotalAmount());
        OrderPushRequest orderPushRequest = new OrderPushRequest().builder()
                .thirdpartyOrderId(String.valueOf(order.getId()))//三方订单id
                .thirdUserId(String.valueOf(order.getPersonId()).substring(0, 10))//三方用户id
                .pharmacyId(Long.valueOf(codexDingDang.getShopId()))//叮当店铺id
                .totalPrice(Long.valueOf(originalTotalPrice.multiply(BigDecimal.valueOf(100)).intValue()))//商品总价格 单位:分
                .totalPay(Long.valueOf(totalPay.multiply(BigDecimal.valueOf(100)).intValue()))//支付金额 单位:分
                .deductionAmount(Long.valueOf(youhui.multiply(BigDecimal.valueOf(100)).intValue()))//三方渠道支付金额 单位:分
                .hadPay(Long.valueOf(order.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue()))//现金支付金额 单位:分
                .deliverPay(Long.valueOf(order.getExpressAmount().multiply(BigDecimal.valueOf(100)).intValue()))//运费 单位:分
                .mobile(orderAddress.getPhone())//下单人手机号
                .city(location)//下单人所在城市
                .build();

        /**是否需要发票**/
        /**发票信息**/
        if(invoiceInformation != null){
            orderPushRequest.setInvoiceType(Integer.valueOf(invoiceInformation.getSource()));
            orderPushRequest.setInvoiceTitle(invoiceInformation.getTitle());
            orderPushRequest.setUserEmail(invoiceInformation.getEmail());
            orderPushRequest.setUserTaxNum(invoiceInformation.getTaxId());
        }
        orderPushRequest.setHospitalName("银川浩瀚众康互联网医院");
        orderPushRequest.setThirdpartyOrderItems(thirdpartyOrderItems);

        OrderPushRequest.OrderAddress thirdpartyOrderAddress =new OrderPushRequest.OrderAddress().builder()
                .address(orderAddress.getAddress())//收货地址
                .mobile(orderAddress.getPhone())//收货人手机号
                .longitude(orderAddress.getLng())//收货地址经度
                .latitude(orderAddress.getLat())//收货地址纬度
                .name(orderAddress.getName())//收货人姓名
                .build();

        orderPushRequest.setThirdpartyOrderAddress(thirdpartyOrderAddress);
        DdkyBaseResponse<Long> ddkyBaseResponse =  ddkyShopApiService.pushOrder(orderPushRequest);
        return ddkyBaseResponse;
    }



    public DdkyBaseResponse<Long> orderServicCfSave(Prescription prescription,
                                                    PersonAddress personAddress,
                                                    List<WesternPrescriptionItemVO> westernPrescriptionItemVOS,
                                                    HuameiOrder order,
                                                    Familyfiles familyfiles,
                                                    InvoiceInformation invoiceInformation
    ) throws Exception {
        BaiduApiUtil.BaiduAddressVO baiduAddressVO= BaiduApiUtil.regeo(personAddress.getLat(),personAddress.getLng());
        personAddress.setLat(String.valueOf(baiduAddressVO.getLat()));
        personAddress.setLng(String.valueOf(baiduAddressVO.getLng()));
        String location = TencentApiUtil.addressProvince(personAddress.getLng(), personAddress.getLat());
        List<OrderPushRequest.OrderItem> thirdpartyOrderItems =new ArrayList<>();
        //商品原总价 = 根据商品价格 * 购买数量
        BigDecimal originalTotalPrice = BigDecimal.ZERO;
        for(WesternPrescriptionItemVO westernPrescriptionItemVO : westernPrescriptionItemVOS){
            CodexDingDang cidex = codexDingDangMapper.getAllInfoById(westernPrescriptionItemVO.getBaseId());
            ShopProductListQueryResponse.ProductInfo productInfo = medicinalService.calcDingDangPriceSkuIdrealTime(cidex.getCode(), Long.valueOf(westernPrescriptionItemVOS.get(0).getMerchantId()));
            cidex.setPrice(new BigDecimal(productInfo.getPrice())
                    .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP));
            log.info("京东下单价格更新：{},{}",productInfo.getSkuId(),productInfo.getPrice());
            // 单个商品原价：单价 * 数量
            BigDecimal singleGoodsPrice = cidex.getPrice().multiply(new BigDecimal(String.valueOf(westernPrescriptionItemVO.getTotalDose())));
            // 累加到总原价
            originalTotalPrice = originalTotalPrice.add(singleGoodsPrice);
            OrderPushRequest.OrderItem orderItem = new OrderPushRequest.OrderItem().builder()
                    .price((cidex.getPrice().multiply(BigDecimal.valueOf(100)).intValue()))//商品价格
                    .skuId(Long.valueOf(cidex.getCode()))//	skuId
                    .quantity(westernPrescriptionItemVO.getTotalDose().intValue())//	购买数量
                    .build();
            thirdpartyOrderItems.add(orderItem);
        }
        //商品原总价
        BigDecimal totalPay = originalTotalPrice.add(order.getExpressAmount()).add(order.getExpressDiscount());
        BigDecimal deliverPay = order.getExpressAmount().add(order.getExpressDiscount());
        //优惠金额
        BigDecimal youhui = totalPay.subtract(order.getTotalAmount());
        OrderPushRequest orderPushRequest = new OrderPushRequest().builder()
                .thirdpartyOrderId(String.valueOf(order.getId()))//三方订单id
                .thirdUserId(String.valueOf(familyfiles.getPersonId()).substring(0, 10))//三方用户id
                .pharmacyId(Long.valueOf(westernPrescriptionItemVOS.get(0).getMerchantId()))//叮当店铺id
                .totalPrice(Long.valueOf(originalTotalPrice.multiply(BigDecimal.valueOf(100)).intValue()))//商品总价格 单位:分
                .totalPay(Long.valueOf(totalPay.multiply(BigDecimal.valueOf(100)).intValue()))//支付金额 单位:分
                .deductionAmount(Long.valueOf(youhui.multiply(BigDecimal.valueOf(100)).intValue()))//三方渠道支付金额 单位:分
                .hadPay(Long.valueOf(order.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue()))//现金支付金额 单位:分
                .deliverPay(Long.valueOf(deliverPay.multiply(BigDecimal.valueOf(100)).intValue()))//运费 单位:分
                .mobile(personAddress.getPhone())//下单人手机号
                .city(location)//下单人所在城市
                .build();

        /**是否需要发票**/
        /**发票信息**/
        if(invoiceInformation != null){
            orderPushRequest.setInvoiceType(Integer.valueOf(invoiceInformation.getSource()));
            orderPushRequest.setInvoiceTitle(invoiceInformation.getTitle());
            orderPushRequest.setUserEmail(invoiceInformation.getEmail());
            orderPushRequest.setUserTaxNum(invoiceInformation.getTaxId());
        }
        orderPushRequest.setHospitalName("银川浩瀚众康互联网医院");
        orderPushRequest.setThirdpartyOrderItems(thirdpartyOrderItems);

        OrderPushRequest.OrderAddress thirdpartyOrderAddress =new OrderPushRequest.OrderAddress().builder()
                .address(personAddress.getLocation() + personAddress.getHouseNumber())//收货地址
                .mobile(personAddress.getPhone())//收货人手机号
                .longitude(personAddress.getLng())//收货地址经度
                .latitude(personAddress.getLat())//收货地址纬度
                .name(personAddress.getRecipient())//收货人姓名
                .build();
        orderPushRequest.setDiagnosisUrl(prescription.getPdfPath());
        orderPushRequest.setThirdpartyOrderAddress(thirdpartyOrderAddress);
        DdkyBaseResponse<Long> ddkyBaseResponse =  ddkyShopApiService.pushOrder(orderPushRequest);
        return ddkyBaseResponse;
    }

    //订单取消接口
    public DdkyBaseResponse<String> orderCancel(String thirdOrderId){
        OrderCancelRequest orderPushRequest = new OrderCancelRequest();
        orderPushRequest.setThirdOrderId(thirdOrderId);
        DdkyBaseResponse<String> ddkyBaseResponse =  ddkyShopApiService.orderCancel(orderPushRequest);
        return ddkyBaseResponse;
    }



}
