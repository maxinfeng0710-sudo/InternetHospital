package com.zeroy.huamei.hospital.rpc.yifeng;

import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.zeroy.huamei.common.BaiduApiUtil;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.RegionalTableService;
import com.zeroy.huamei.hospital.address.vo.RegionalTableVO;
import com.zeroy.huamei.hospital.api.yifeng.dto.PharmacyDataDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexYf;
import com.zeroy.huamei.hospital.codex.mapper.CodexYfMapper;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.req.OrderRequest;
import com.zeroy.huamei.hospital.thirdParty.yifeng.util.OtpSignHelper;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import com.zeroy.huamei.shop.entity.InvoiceInformation;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class YfClient {

    private final CodexYfMapper codexYfMapper;
    private final RegionalTableService regionalTableService;
    private final IZeroyOrganizationService zeroyOrganizationService;
    private final IZeroyUserinfoService zeroyUserinfoService;
    private final IRequestLogService requestLogService;

    @Value("${yf.order-url}")
    private String ORDER_HOST = "http://jot-te.pharmacyyf.com/jot-sales/callback/platform/hmhl/createOrder";

    @Value("${yf.goods-url}")
    private String GOODS_HOST = "http://jot-te.pharmacyyf.com/jot-sales/callback/platform/hmhl/listChannelGoods";

    @Value("${yf.cancel-host}")
    private String CANCEL_HOST = "http://jot-te.pharmacyyf.com/jot-sales/OrderService/cancelByPlatformTradCode";

    @Value("${yf.pdf-url}")
    private String PDF_URL = "https://app.hmhlwyy.com/downPrescription/";

    @Value("${yf.access-key-id}")
    private String ACCESS_KEY_ID = "VSNTANtr5d4ZPWWm";

    @Value("${yf.access-key-secret}")
    private String ACCESS_KEY_SECRET = "rDCj5qY6wphrm35pwG4hQkdiGmfFwy9E";

    @Value("${yf.merchant-id}")
    private String merchantId;


    /**
     * 商品 - 查询商品信息
     */
    public List<PharmacyDataDTO> fetchPharmacyData(Long merchantId,List<String> codexYfs) throws IOException {
        JSONObject body = new JSONObject();
        body.put("platformStoreCode", merchantId);
        body.put("skuCodes",codexYfs);
        body.put("_openx_head", OtpSignHelper.buildSignHeader(ACCESS_KEY_ID, ACCESS_KEY_SECRET));
        log.info("益丰药品价格请求++++++" + body.toJSONString());
        String resp = HttpUtil.post(GOODS_HOST, JSON.toJSONString(body));
        log.info("益丰药品价格请求++++++" + resp);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 将整个JSON字符串解析为Map对象
        Map<String, Object> map = null;
        try {
            map = objectMapper.readValue(resp, Map.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        // 获取channelGoods部分的数据
        List<Map<String, Object>> channelGoodsList = (List<Map<String, Object>>) map.get("channelGoods");
        // 将channelGoods部分的数据转换为PharmacyDataDTO对象列表
        List<PharmacyDataDTO> pharmacyDataDTOS = objectMapper.convertValue(channelGoodsList,
                TypeFactory.defaultInstance().constructCollectionType(List.class, PharmacyDataDTO.class));
        // 过滤：去除 stock <= 0 的数据（空、0、负数都删掉）
        if (pharmacyDataDTOS != null) {
            pharmacyDataDTOS.removeIf(vo -> {
                // 空值直接过滤
                if (StrUtil.isBlank(vo.getStock())) {
                    return true;
                }
                try {
                    // 转数字并判断
                    int stockNum = Integer.parseInt(vo.getStock().trim());
                    return stockNum <= 0;
                } catch (Exception e) {
                    // 转数字失败也过滤
                    return true;
                }
            });
        }
        if(pharmacyDataDTOS == null){
            return new ArrayList<>();
        } else {
            return pharmacyDataDTOS;
        }
    }

    /**
     * 根据平台交易编号取消订单
     */
    public String cancelByPlatformTradCode(String platformTradeCode) {
        JSONObject body = new JSONObject();
        body.put("merchantCode", "yfdyf");
        body.put("platform","HMHL");
        body.put("platformTradeCode", platformTradeCode);
        body.put("reason","用户主动取消");
        body.put("_openx_head", OtpSignHelper.buildSignHeader(ACCESS_KEY_ID, ACCESS_KEY_SECRET));
        log.info("益丰根据平台交易编号取消订单++++++" + body.toJSONString());
        String resp = HttpUtil.post(CANCEL_HOST, JSON.toJSONString(body));
        log.info("益丰根据平台交易编号取消订单++++++" + resp);
        // 日志
        requestLogService.saveYiFeng(CANCEL_HOST,
                com.alibaba.fastjson.JSON.toJSONString(body),
                resp, true);
        return resp;
    }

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
     * @Param codexYf 药房ID
     */
    public String orderServicSave(Prescription prescription,
                                      PersonAddress personAddress,
                                      List<WesternPrescriptionItemVO> westernPrescriptionItemVOS,
                                      HuameiOrder order,
                                      Familyfiles familyfiles,
                                      ZeroyDoctor zeroyDoctor,
                                      MedicalRecord medicalRecord,
                                      InvoiceInformation invoiceInformation
                                      ) throws JsonProcessingException {
        JSONObject body = JSONObject.parseObject(createOrderJson(prescription,personAddress,westernPrescriptionItemVOS,order,familyfiles,zeroyDoctor,medicalRecord,invoiceInformation));
        body.put("_openx_head", OtpSignHelper.buildSignHeader(ACCESS_KEY_ID, ACCESS_KEY_SECRET));
        log.info("益丰处方请求++++++" + body.toJSONString());
        String resp = HttpUtil.post(ORDER_HOST, JSON.toJSONString(body));
        log.info("益丰处方返回++++++" + resp);
        // 日志
        requestLogService.saveYiFeng(ORDER_HOST,
                com.alibaba.fastjson.JSON.toJSONString(body),
                resp, true);
        return resp;
    }

    /**
     * 拼装信息 -处方
     * @Param prescription 处方数据
     * @Param personAddress 收货人地址
     * @Param westernPrescriptionItemVOS 商品信息
     * @Param order 订单表信息
     * @Param familyfiles 问诊人明细
     * @Param zeroyDoctor 医生信息明细
     * @Param medicalRecord 门诊病历
     * @Param invoiceInformation 发票信息
     */
    private  String createOrderJson(Prescription prescription,
                                    PersonAddress personAddress,
                                    List<WesternPrescriptionItemVO> westernPrescriptionItemVOS,
                                    HuameiOrder order,
                                    Familyfiles familyfiles,
                                    ZeroyDoctor zeroyDoctor,
                                    MedicalRecord medicalRecord,
                                    InvoiceInformation invoiceInformation
    ) throws JsonProcessingException {
        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setMerchantCode("yfdyf");

        /**订单信息**/
        OrderRequest.OrderDetail orderDetail = new OrderRequest.OrderDetail();
        orderDetail.setPlatformCode("HMHL");
        orderDetail.setPlatformTradeCode(String.valueOf(order.getId()));

        /**是否需要发票**/
        /**发票信息**/
        if(invoiceInformation == null){
            orderDetail.setNeedInvoice(false);
        } else {
            orderDetail.setNeedInvoice(true);
            OrderRequest.Invoice invoice = new OrderRequest.Invoice();
            invoice.setTaxId(invoiceInformation.getTaxId());
            invoice.setTitle(invoiceInformation.getTitle());
            invoice.setPhone(AesEncryptUtil.desEncrypt(familyfiles.getTelephone()));
            invoice.setEmail(invoiceInformation.getEmail());
            orderDetail.setInvoice(invoice);
        }

        /**订单价钱信息**/
        OrderRequest.Amount amount = new OrderRequest.Amount();
        amount.setFreight(order.getExpressAmount().multiply(BigDecimal.valueOf(100)).intValue());
        amount.setNeedPayAmount(order.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue());
        orderDetail.setAmount(amount);

        /**商品信息**/
        CodexYf codexYf = null;
        List<OrderRequest.Goods> goods = new ArrayList<>();
        //优惠价格计算
        BigDecimal originalTotalPrice = new BigDecimal(0);
        for(WesternPrescriptionItemVO witem : westernPrescriptionItemVOS){
            OrderRequest.Goods good = new OrderRequest.Goods();
            List<CodexYf> codexYfs = codexYfMapper.selectList(new LambdaQueryWrapper<CodexYf>().eq(CodexYf::getBaseId, witem.getBaseId()));
            codexYf = codexYfs.get(0);
            good.setSkuCode(codexYf.getCode());
            //"阿莫西林胶囊 (益萨林) 0.5克*36粒 哈药集团制药总厂"
            good.setGoodsName(witem.getGeneralName() + witem.getSpec() + witem.getProductArea());
            BigDecimal pricePerDose = witem.getOriginalPriceNonScribed().divide(witem.getTotalDose(), 2, RoundingMode.HALF_UP);
            good.setSalePrice(pricePerDose.multiply(BigDecimal.valueOf(100)).intValue());
            good.setQuantity(witem.getTotalDose());
            originalTotalPrice = originalTotalPrice.add(witem.getOriginalPriceNonScribed());
            goods.add(good);
        }
        amount.setGoodsTotalAmount(originalTotalPrice.multiply(BigDecimal.valueOf(100)).intValue());
        originalTotalPrice = originalTotalPrice.subtract(order.getTotalAmount());
        originalTotalPrice = originalTotalPrice.add(order.getExpressAmount());
        amount.setPlatformSubsidyAmount(originalTotalPrice.multiply(BigDecimal.valueOf(100)).intValue());
        amount.setPreferentialAmount(originalTotalPrice.multiply(BigDecimal.valueOf(100)).intValue());
        orderRequest.setPlatformStoreCode(String.valueOf(westernPrescriptionItemVOS.get(0).getMerchantId()));
        orderDetail.setGoodses(goods);

        /**收货人信息**/
        OrderRequest.Receiver receiver = new OrderRequest.Receiver();
        receiver.setName(personAddress.getRecipient());
        receiver.setPhone(personAddress.getPhone());
        /**收货人地址**/
        List<RegionalTableVO> regionalTableVOList = regionalTableService.regionalTableVOList(personAddress.getDistrictCode());
        RegionalTableVO regionalTableVO = regionalTableVOList.get(0);
        OrderRequest.Address address = new OrderRequest.Address();
        address.setProvince(regionalTableVO.getProvinceName());
        address.setProvinceCode(regionalTableVO.getProvinceCode());
        address.setCity(regionalTableVO.getCityName());
        address.setCityCode(regionalTableVO.getCityCode());
        address.setDistrict(regionalTableVO.getDistrictName());
        address.setDistrictCode(regionalTableVO.getDistrictCode());
        address.setDetailAddress(personAddress.getLocation() + personAddress.getHouseNumber());
        double[] gcj = bd09ToGcj02( Double.parseDouble(personAddress.getLng()),Double.parseDouble(personAddress.getLat()));
        address.setLatitude(String.valueOf(gcj[1]));
        address.setLongitude(String.valueOf(gcj[0]));
        receiver.setAddress(address);
        orderDetail.setReceiver(receiver);
        /**运单信息**/
        OrderRequest.Delivery delivery = new OrderRequest.Delivery();
        delivery.setLogisticsType("RIGHT_AWAY");
        orderDetail.setDelivery(delivery);
        /**评审项(订单处方数据填prescription,订单附属数据填orderAdditional)**/
        List<OrderRequest.ReviewParams> reviewParamses = new ArrayList<>();
        OrderRequest.ReviewParams reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("处方姓名(限制16个字节，8个汉字)");
        reviewParams.setKey("useDrugName");
        reviewParams.setValue(familyfiles.getName());
        reviewParamses.add(reviewParams);
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("处方性别：0为男，1为女");
        reviewParams.setKey("sex");
        String sex = IdcardUtil.getGenderByIdCard(AesEncryptUtil.desEncrypt(familyfiles.getIdCard())) == 1 ? "0" : "1";
        reviewParams.setValue(sex);
        reviewParamses.add(reviewParams);
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("电话号码");
        reviewParams.setKey("phoneNumber");
        reviewParams.setValue(AesEncryptUtil.desEncrypt(familyfiles.getTelephone()));
        reviewParamses.add(reviewParams);
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("患者年龄(一岁内支持传小数，出生日期与年龄可以任选一个，优先选填年龄)");
        reviewParams.setKey("age");
        reviewParams.setValue(String.valueOf(IdcardUtil.getAgeByIdCard(AesEncryptUtil.desEncrypt(familyfiles.getIdCard()))));
        reviewParamses.add(reviewParams);
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("用户id");
        reviewParams.setKey("code");
        reviewParams.setValue(String.valueOf(familyfiles.getId()));
        reviewParamses.add(reviewParams);
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("处方单诊断");
        reviewParams.setKey("diagnosed");
        reviewParams.setValue(medicalRecord.getDiagnosis());
        reviewParamses.add(reviewParams);
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("医生编码");
        reviewParams.setKey("sourceCode");
        reviewParams.setValue(String.valueOf(zeroyDoctor.getId()));
        reviewParamses.add(reviewParams);
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("医院名称");
        reviewParams.setKey("company");
        reviewParams.setValue("银川浩瀚众康互联网医院");
        reviewParamses.add(reviewParams);
        ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(zeroyDoctor.getUserId());
        ZeroyOrganization zeroyOrganization = zeroyOrganizationService.getById(zeroyUserinfo.getOrganizationId());
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("科室");
        reviewParams.setKey("dept");
        reviewParams.setValue(zeroyOrganization.getOrganizationName());
        reviewParamses.add(reviewParams);
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("医生姓名");
        reviewParams.setKey("sourceName");
        reviewParams.setValue(zeroyDoctor.getName());
        reviewParamses.add(reviewParams);
        reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("处方图片地址");
        reviewParams.setKey("prescriptionUrl");
        reviewParams.setValue(prescription.getPdfPath());
        reviewParamses.add(reviewParams);
        orderDetail.setReviewParamses(reviewParamses);
        orderRequest.setOrderDetail(orderDetail);
        ObjectMapper mapper = new ObjectMapper();
        String jsonRequest = mapper.writeValueAsString(orderRequest);
        return jsonRequest;
    }

    private static final double PI   = 3.1415926535897932384626;
    /** 百度算法专用常量 ≈ 52.36，不是普通 PI */
    private static final double X_PI = PI * 3000.0 / 180.0;

    public static double[] bd09ToGcj02(double lng, double lat) {
        BaiduApiUtil.BaiduAddressVO baiduAddressVO= BaiduApiUtil.regeo(String.valueOf(lat),String.valueOf(lng));
        lng = baiduAddressVO.getLng();
        lat = baiduAddressVO.getLat();
        double x = lng - 0.0065;
        double y = lat - 0.006;
        double z     = Math.sqrt(x * x + y * y) - 0.00002 * Math.sin(y * X_PI);
        double theta = Math.atan2(y, x)         - 0.000003 * Math.cos(x * X_PI);
        return new double[]{ z * Math.cos(theta), z * Math.sin(theta) };
    }

    public static void main(String[] args) {
        // 百度坐标
        double bdLng = 121.487239;
        double bdLat = 31.232517;
        // 转换为高德
        double[] gcj = bd09ToGcj02(bdLng, bdLat);

        // 输出结果
        System.out.println("高德经度：" + gcj[0]);
        System.out.println("高德纬度：" + gcj[1]);
    }
    /**
     * 订单下行 - 创建订单
     * @Param orderAddress 订单地址
     * @Param orderGoods 订单商品
     * @Param order 商品信息
     * @Param invoiceInformation 订单发票
     */
    public String orderServicSaveFcf(OrderAddress orderAddress,
                                         List<OrderGoods> orderGoods,
                                         ShopOrder order,
                                         InvoiceInformation invoiceInformation
    ) throws JsonProcessingException {
        JSONObject body = JSONObject.parseObject(createOrderJsonFcf(orderAddress,orderGoods,order,invoiceInformation));
        body.put("_openx_head", OtpSignHelper.buildSignHeader(ACCESS_KEY_ID, ACCESS_KEY_SECRET));
        log.info("益丰下单接口入参：{}" , body.toJSONString());
        String resp = HttpUtil.post(ORDER_HOST, JSON.toJSONString(body));
        log.info("益丰下单接口出参：{}" + resp);
        // 日志
        requestLogService.saveYiFeng(ORDER_HOST,
                com.alibaba.fastjson.JSON.toJSONString(body),
                resp, true);
        return resp;
    }

    /**
     * 拼装信息 -非处方
     * @Param personAddress 收货人地址
     * @Param westernPrescriptionItemVOS 商品信息
     * @Param order 订单表信息
     * @Param invoiceInformation 发票信息
     */
    private  String createOrderJsonFcf(OrderAddress orderAddress,
                                    List<OrderGoods> orderGoods,
                                    ShopOrder order,
                                    InvoiceInformation invoiceInformation
    ) throws JsonProcessingException {
        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setMerchantCode("yfdyf");
        /**订单信息**/
        OrderRequest.OrderDetail orderDetail = new OrderRequest.OrderDetail();
        orderDetail.setPlatformCode("HMHL");
        String outTradeNo = order.getId() + order.getId() + order.getId() + "";
        orderDetail.setPlatformTradeCode(outTradeNo);
        /**是否需要发票**/
        /**发票信息**/
        if(invoiceInformation == null){
            orderDetail.setNeedInvoice(false);
        } else {
            orderDetail.setNeedInvoice(true);
            OrderRequest.Invoice invoice = new OrderRequest.Invoice();
            invoice.setTaxId(invoiceInformation.getTaxId());
            invoice.setTitle(invoiceInformation.getTitle());
            invoice.setPhone(orderAddress.getPhone());
            invoice.setEmail(invoiceInformation.getEmail());
            orderDetail.setInvoice(invoice);
        }
        /**订单价钱信息**/
        OrderRequest.Amount amount = new OrderRequest.Amount();
        //门诊险
        BigDecimal insuranceClaim = order.getInsuranceClaim();
        amount.setFreight(order.getExpressAmount().multiply(BigDecimal.valueOf(100)).intValue());
        if(insuranceClaim.compareTo(BigDecimal.ZERO) > 0) {
            //商品总价 (分) (必填)
            amount.setGoodsTotalAmount(order.getOriginalGoodsAmount().multiply(BigDecimal.valueOf(100)).intValue());
            //用户应付金额 (分) (必填)
            amount.setNeedPayAmount(order.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue());
            //平台补贴金额(分)
            amount.setPlatformSubsidyAmount(insuranceClaim.add(order.getGoodsDiscount()).multiply(BigDecimal.valueOf(100)).intValue());
            //平台补贴金额(分)
            amount.setPreferentialAmount(insuranceClaim.add(order.getGoodsDiscount()).multiply(BigDecimal.valueOf(100)).intValue());
        } else {
            BigDecimal price = order.getGoodsActualAmount().add(order.getGoodsDiscount());
            //商品总价 (分) (必填)
            amount.setGoodsTotalAmount(price.multiply(BigDecimal.valueOf(100)).intValue());
            //用户应付金额 (分) (必填)
            amount.setNeedPayAmount(order.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue());
            BigDecimal youhui = order.getExpressDiscount().add(order.getGoodsDiscount());
            //平台补贴金额(分)
            amount.setPlatformSubsidyAmount(youhui.multiply(BigDecimal.valueOf(100)).intValue());
            //平台补贴金额(分)
            amount.setPreferentialAmount(youhui.multiply(BigDecimal.valueOf(100)).intValue());
        }
        orderDetail.setAmount(amount);
        /**商品信息**/
        CodexYf codexYf = null;
        List<OrderRequest.Goods> goods = new ArrayList<>();
        for(OrderGoods orderGood : orderGoods){
            OrderRequest.Goods good = new OrderRequest.Goods();
            List<CodexYf> codexYfs = codexYfMapper.selectList(new LambdaQueryWrapper<CodexYf>().eq(CodexYf::getBaseId, orderGood.getBizId()));
            codexYf = codexYfs.get(0);
            good.setSkuCode(codexYf.getCode());
            //"阿莫西林胶囊 (益萨林) 0.5克*36粒 哈药集团制药总厂"
            JSONObject extraInfo = JSONObject.parseObject(orderGood.getGoodsExtraInfo());
            good.setGoodsName(orderGood.getGoodsName() + extraInfo.getString("spec") + extraInfo.get("approvalNumber"));
            BigDecimal priceYuan = orderGood.getGoodsPrice();//orderGood.getOriginalPrice() != null ? orderGood.getOriginalPrice() : orderGood.getGoodsPrice();
            good.setSalePrice(priceYuan.multiply(BigDecimal.valueOf(100)).intValue());
            good.setQuantity(BigDecimal.valueOf(orderGood.getGoodsCount()));
            goods.add(good);
        }
        orderRequest.setPlatformStoreCode(String.valueOf(orderGoods.get(0).getMerchantId()));
        orderDetail.setGoodses(goods);
        /**收货人信息**/
        OrderRequest.Receiver receiver = new OrderRequest.Receiver();
        receiver.setName(orderAddress.getName());
        receiver.setPhone(orderAddress.getPhone());
        /**收货人地址**/
        List<RegionalTableVO> regionalTableVOList = regionalTableService.regionalTableVOList(orderAddress.getDistrictCode());
        RegionalTableVO regionalTableVO = regionalTableVOList.get(0);
        OrderRequest.Address address = new OrderRequest.Address();
        address.setProvince(regionalTableVO.getProvinceName());
        address.setProvinceCode(regionalTableVO.getProvinceCode());
        address.setCity(regionalTableVO.getCityName());
        address.setCityCode(regionalTableVO.getCityCode());
        address.setDistrict(regionalTableVO.getDistrictName());
        address.setDistrictCode(regionalTableVO.getDistrictCode());
        address.setDetailAddress(orderAddress.getAddress());
        double[] gcj = bd09ToGcj02( Double.parseDouble(orderAddress.getLng()),Double.parseDouble(orderAddress.getLat()));
        address.setLatitude(String.valueOf(gcj[1]));
        address.setLongitude(String.valueOf(gcj[0]));
        receiver.setAddress(address);
        orderDetail.setReceiver(receiver);
        /**运单信息**/
        OrderRequest.Delivery delivery = new OrderRequest.Delivery();
        delivery.setLogisticsType("RIGHT_AWAY");
        orderDetail.setDelivery(delivery);
        orderRequest.setOrderDetail(orderDetail);
        ObjectMapper mapper = new ObjectMapper();
        String jsonRequest = mapper.writeValueAsString(orderRequest);
        return jsonRequest;
    }

    /**
     * 获取调起微信支付的参数
     */
    public JSONObject createWxPay(String openId,
                                  String thirdPartyId,
                                  int amount,
                                  String appRedirectUrl)  {

        JSONObject jsonObject =new JSONObject();
        jsonObject.put("amount",amount);
        //益丰侧确定的 appId
        jsonObject.put("appId","HMHL");
        //支付后跳转三方应用回调地址
        jsonObject.put("appRedirectUrl",appRedirectUrl);
        //益丰大药房商户号，固定值：5c49b2b72adc9100015f02ca
        jsonObject.put("merchantId",merchantId);
        //三方调用益丰侧创单接口生成的订单号
        jsonObject.put("orderCode",thirdPartyId);
        //三方调用益丰侧创单接口生成的订单号，与orderCode一致
        jsonObject.put("payBillCode",thirdPartyId);
        //三方小程序的openId
        jsonObject.put("mpOpenId",openId);
        //渠道类别
        jsonObject.put("channelType","YF");
        jsonObject.put("version","v2");
        return jsonObject;
    }

/*    public static void main(String[] args) {

        System.out.printf(String.valueOf(IdcardUtil.getGenderByIdCard("230123199511180634")));
    }*/
}
