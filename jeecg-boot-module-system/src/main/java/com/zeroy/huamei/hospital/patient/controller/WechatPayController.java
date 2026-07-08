package com.zeroy.huamei.hospital.patient.controller;

import com.alibaba.fastjson.JSONObject;
import com.github.binarywang.wxpay.bean.notify.WxPayNotifyResponse;
import com.github.binarywang.wxpay.bean.notify.WxPayOrderNotifyResult;
import com.github.binarywang.wxpay.bean.notify.WxPayRefundNotifyResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.zeroy.huamei.common.ChuanglanUtil;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.optometryOrder.entity.OptometryOrder;
import com.zeroy.huamei.hospital.optometryOrder.service.OptometryOrderService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.patient.dto.*;
import com.zeroy.huamei.hospital.patient.service.WeChatPayService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.taiKangPayOrder.entity.TaiKangPayOrder;
import com.zeroy.huamei.hospital.taiKangPayOrder.service.TaiKangPayService;
import com.zeroy.huamei.shop.dto.InvoiceDataDTO;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.InvoiceInformationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.RedisUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@RestController
@RequestMapping("/wxpay")
@Slf4j
@RequiredArgsConstructor
public class WechatPayController {

    private final WeChatPayService payService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final IPrescriptionService prescriptionService;
    private final IPharmacyService pharmacyService;
    private final IShopOrderService shopOrderService;
    private final IPersonService personService;
    private final OptometryOrderService optometryOrderService;
    private final RedisUtil redisUtil;
    private final TaiKangPayService taiKangPayService;
    private final InvoiceInformationService invoiceDataService;
    private final WeChatPayService weChatPayService;


    private final Object lock = new Object();

    // 退款接口调用时间间隔
    private final long REFUND_TIME_INTERVAL = 60 * 1000L;
    // 退款接口最近调用时间
    private long nextRefundTime = 0;

    @Value("${taikang.host}")
    private String taiKangPayHost;


    @Value("${business-system.url.ztshopCallbackHost}")
    private String ztshopCallbackHost;

    @Value("${externalAppPay.externalJumpUrl}")
    private String externalJumpUrl;

    @Value("${wxpay.externalAppNotifyUrl}")
    private String externalCallBack;

    @Value("${mall.redirectUrl}")
    private String mallHost;


    @PostMapping("/shopPaySuccessCallBackbuchang/{id}")
    public void shopPaySuccessCallBackbuchang(@PathVariable("id") String id) throws Exception {
        ShopOrder order = shopOrderService.getById(id);
        payService.shopPaySuccessCallBackbuchang(null,order);
    }
    /**
     * 创建微信订单给客户端
     */
    @PostMapping("/pay/{type}")
    public Result<?> appPayUnifiedRequest(@PathVariable("type") String type,
                                          @RequestBody @Validated PayRequestDTO dto,
                                          HttpServletRequest req) throws Exception {
        boolean lock = redisUtil.getLock(dto.getOpenId() + dto.getId(), 5);
        if (!lock) {
            return Result.error("请勿重复提交支付请求！");
        }
        log.info("统一下单的生成的参数:{}", dto);
        if ("interrogation".equals(type)) {
            QuoteInterrogation interrogation = quoteInterrogationService.getById(dto.getId());
            Object createOrderResult = payService.createInterrogationOrder(dto.getTitle(), interrogation, dto.getOpenId());
            log.info("统一下单的生成的参数:{}", createOrderResult);
            JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
            jsonObject.put("outTradeNo", dto.getId().toString());
            return Result.OK(jsonObject);
        } else if ("prescription".equals(type)) {
            HuameiOrder order = huameiOrderService.getById(dto.getId());
            if (!prescriptionService.stockEnough(order)) {
                return Result.error("您的处方中部分药品库存不足！请联系医生修改处方！");
            }
            if (!prescriptionService.reimbursementEnough(order)) {
                huameiOrderService.updateById(order);
                return Result.error("报销额度不足，将重新计算价格，请重新支付");
            }
            return payService.createPrescriptionOrder(dto.getTitle(), order, dto.getOpenId(),req,dto.getPaymentIdentifier());
            //{
            //	"appId": "wx7a5aad7cd971387c",
            //	"timeStamp": 1710223442,
            //	"nonceStr": "LKmzbdOTVvsrR5c0",
            //	"packageValue": "prepay_id=wx121404020999943cf7947b639ec98c0000",
            //	"signType": "MD5",
            //	"paySign": "53AF1770DC403364F492053EFF1976E4",
            //   "outTradeNo":"3532708645252972547"
            //}
        } else if ("shop".equals(type)) {
            ShopOrder order = shopOrderService.getById(dto.getId());
            if (!prescriptionService.reimbursementEnough(order)) {
                shopOrderService.updateById(order);
                return Result.error("报销额度不足，将重新计算价格，请重新支付");
            }
            Result<?> createOrderResult = payService.createShopOrder(dto.getTitle(), order, dto.getOpenId());
            log.info("统一下单的生成的参数:{}", createOrderResult);
            return createOrderResult;
        }
        return Result.error("请求路径错误。不存在的订单类型");
    }

    /**
     * 创建眼科服务微信订单给客户端
     */
    @PostMapping("/optometryPay")
    public Result<?> appPayOptometry(@RequestBody @Validated OptometryDTO dto){
        OptometryOrder order = new OptometryOrder();
        order.setOpenId(dto.getOpenId());
        order.setStatus(0);
        order.setPayTime(new Date());
        optometryOrderService.save(order);
        Object createOrderResult = payService.createOptometryOrder(dto,order);
        log.info("统一下单的生成的参数:{}", createOrderResult);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
        jsonObject.put("outTradeNo", order.getId().toString());
        return Result.OK(jsonObject);
    }

    /**
     * AIA项目10元
     */
    @PostMapping("/commissionFee")
    public Result<?> commissionFee(@RequestBody @Validated PayRequestDTO dto) throws Exception {
        boolean lock = redisUtil.getLock(dto.getOpenId() + dto.getOpenId() + dto.getId(), 5);
        if (!lock) {
            return Result.error("请勿重复提交支付请求！");
        }
        HuameiOrder order = huameiOrderService.getById(dto.getId());
        if(order.getFeeStatus() != null && order.getFeeStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID){
            return Result.error(400,"订单支付成功！");
        } else {
            return payService.commissionFee(order, dto.getOpenId());
        }
    }

    /**
     * AIA项目10元回调
     */
    @PostMapping(value = {"/feeNotify/{source}","/feeNotify"})
    public String feeNotify(@PathVariable(value = "source",required = false) Integer source, @RequestBody String xmlData) {
        log.info("feeNotify来自微信支付的回调:{},{}", xmlData, source);
        try {
            Pharmacy pharmacy = null;
            if (source != null) {
                pharmacy = pharmacyService.getBySource(source);
            }
            WxPayOrderNotifyResult result = payService.wxPayService(null).parseOrderNotifyResult(xmlData);
            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                log.info("等待进入AIA处方微信支付完成回调");
                synchronized (lock) {
                    log.info("进入AIA处方微信支付完成回调");
                    payService.feeNotify(result.getOutTradeNo(), result.getTransactionId());
                }
                log.info("完成进入处方微信支付AIA完成回调");
            }
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }

    /**
     * AIA项目退款回调
     *
     * @param xmlData
     * @return
     */
    @PostMapping(value = "/refundFeeNotify/{source}")
    public String refundNotify(@PathVariable(value = "source",required = false) Integer source, @RequestBody String xmlData) {
        log.info("AIA项目退款远程回调:{}", xmlData);
        try {
            Pharmacy pharmacy = null;
            if (source != null) {
                pharmacy = pharmacyService.getBySource(source);
            }
            WxPayRefundNotifyResult result = payService.wxPayService(null).parseRefundNotifyResult(xmlData);
            if ("SUCCESS".equals(result.getReturnCode())) {
                HuameiOrder huameiOrder = huameiOrderService.getByFeeTransactionNo(result.getReqInfo().getTransactionId());
                huameiOrder.setFeeStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
                huameiOrderService.updateById(huameiOrder);
                Prescription prescription = prescriptionService.getById(huameiOrder.getPrescriptionId());
                QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
                quoteInterrogation.setFeeStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND);
                quoteInterrogationService.updateById(quoteInterrogation);
            }
            return WxPayNotifyResponse.success("成功");
        } catch (Exception e) {
            return WxPayNotifyResponse.fail("失败");
        }
    }


    /**
     * 创建泰康服务微信订单给客户端
     */
    @PostMapping("/taiKangPay")
    public Result<?> appPayTaiKang(@RequestBody @Validated TaiKangDTO dto, HttpServletRequest request){
        TaiKangPayOrder order = new TaiKangPayOrder();
        order.setStatus(0);
        order.setPayTime(new Date());
        order.setPayMoney(dto.getPayAmount());
        order.setTaiKangOrder(dto.getOrderId());
        order.setCreateTime(new Date());
        taiKangPayService.save(order);
        Object createOrderResult = payService.createTaiKangOrder(dto,order,request,taiKangPayHost);
        log.info("统一下单的生成的参数:{}", createOrderResult);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
        jsonObject.put("outTradeNo", order.getId().toString());
        String mwebUrl = jsonObject.getString("mwebUrl");
        jsonObject.put("mwebUrl",mwebUrl + "&redirect_url="+taiKangPayHost+"tkgh?orderId="+dto.getOrderId());
        return Result.OK(jsonObject);
    }



    /**
     * 创建商城支付微信订单给客户端
     */
    @PostMapping("/appPayMall")
    public Result<?> appPayMall(@RequestBody @Validated MallDTO dto, HttpServletRequest request){
        Object createOrderResult = payService.createMallOrder(dto,request,mallHost);
        log.info("统一下单的生成的参数:{}", createOrderResult);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
        jsonObject.put("outTradeNo", dto.getOrderId());
        String mwebUrl = jsonObject.getString("mwebUrl");
        jsonObject.put("mwebUrl",mwebUrl + "&redirect_url=https://app.hmhlwyy.com/payres");
        return Result.OK(jsonObject);
    }

    /**
     * 创建统一微信订单给客户端
     */
    @PostMapping("/externalAppPay")
    public Result<?> externalAppPay(@RequestBody @Validated ExternalAppPayDTO dto, HttpServletRequest request){
        Object createOrderResult = payService.externalAppPay(dto,request,externalCallBack,externalJumpUrl);
        log.info("统一下单的生成的参数:{}", createOrderResult);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
        jsonObject.put("appId",jsonObject.getString("appId"));
        jsonObject.put("timeStamp",jsonObject.getString("timeStamp"));
        jsonObject.put("nonceStr", jsonObject.getString("nonceStr"));
        jsonObject.put("package",jsonObject.getString("packageValue"));
        jsonObject.put("signType", "MD5");
        jsonObject.put("paySign",jsonObject.getString("paySign"));
        log.info("统一下单的生成的参数:{}", jsonObject);
        return Result.OK(jsonObject);
    }


    /**
     * fesco创建统一微信订单给客户端
     */
    @PostMapping("/fescoExternalAppPay")
    public Result<?> fescoExternalAppPay(@RequestBody @Validated ExternalAppPayDTO dto, HttpServletRequest request){
        Object createOrderResult = payService.fescoExternalAppPay(dto,request, dto.getCallbackUrl(), externalJumpUrl);
        log.info("fesco商城统一下单的生成的参数:{}", createOrderResult);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(createOrderResult));
        jsonObject.put("appId",jsonObject.getString("appId"));
        jsonObject.put("timeStamp",jsonObject.getString("timeStamp"));
        jsonObject.put("nonceStr", jsonObject.getString("nonceStr"));
        jsonObject.put("package",jsonObject.getString("packageValue"));
        jsonObject.put("signType", "MD5");
//        jsonObject.put("codeUrl", jsonObject.getString("codeUrl"));
//        jsonObject.put("prepayId", jsonObject.getString("prepay_id"));
        jsonObject.put("paySign",jsonObject.getString("paySign"));
        log.info("fesco商城统一下单的生成的参数:{}", jsonObject);
        return Result.OK(jsonObject);
    }

    /**
     * 生成随机字符串
     * @param length 字符串长度
     * @return 随机字符串
     */
    private static String generateNonceStr(int length) {
        String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 生成微信支付签名
     * @param apiKey 商户API密钥
     * @return 签名结果
     */
    public static String generateSign(JSONObject jsonObject, String apiKey) {
        // 1. 按参数名ASCII码从小到大排序
        List<String> keys = new ArrayList<>(jsonObject.keySet());
        Collections.sort(keys);

        // 2. 拼接键值对
        StringBuilder stringA = new StringBuilder();
        for (String key : keys) {
            Object value = jsonObject.get(key);
            // 过滤空值、sign和key字段
            if (value != null && !"".equals(value.toString().trim()) &&
                    !"sign".equals(key) && !"key".equals(key)) {
                // 处理数值类型，确保转换为字符串
                String strValue = (value instanceof Number) ?
                        String.valueOf(value) : value.toString();
                stringA.append(key).append("=").append(strValue).append("&");
            }
        }

        // 3. 拼接API密钥
        String stringSignTemp = stringA.append("key=").append(apiKey).toString();

        // 4. MD5加密并转大写
        return md5(stringSignTemp).toUpperCase();
    }

    /**
     * MD5加密方法
     * @param input 输入字符串
     * @return 加密后的字符串
     */
    private static String md5(String input) {
        MessageDigest md = null;
        try {
            md = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        byte[] messageDigest = md.digest(input.getBytes());
        StringBuilder hexString = new StringBuilder();
        for (byte b : messageDigest) {
            String hex = String.format("%02x", b);
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * 支付是否成功验证
     *
     * @return
     */
    @PostMapping(value = "/checkWxPay/{type}")
    public Result<?> checkWxPay(@PathVariable("type") String type, @RequestBody PayRequestDTO dto) {
        log.info("支付是否成功验证:{}", dto);
        if ("interrogation".equals(type)) {
            QuoteInterrogation interrogation = quoteInterrogationService.getById(dto.getId());
            if (interrogation.getMType() == ConstantUtil.QUOTE_INTERROGATION_M_STATUS_UNPAID) {
                return Result.error("未支付");
            }
            return Result.OK("操作成功");
        } else if ("prescription".equals(type)) {
            HuameiOrder order = huameiOrderService.getById(dto.getId());
            if (order.getStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID) {
                return Result.error("未支付");
            }
            return Result.OK("操作成功");
        }else if ("optometry".equals(type)){
            OptometryOrder optometryOrder = optometryOrderService.getById(dto.getId());
            log.info("OptometryOrder 数据{}",optometryOrder);
            if (optometryOrder.getStatus() == ConstantUtil.OPTOMETRY_STATUS_UNPAID){
                return Result.error("未支付");
            }
            return Result.OK("操作成功");
        }
        return Result.error("请求路径错误。不存在的订单类型");
    }

    @PostMapping("/interrogationNotify")
    public String interrogationNotify(@RequestBody String xmlData) {
        log.info("来自微信支付的回调:{}", xmlData);
        try {
            WxPayOrderNotifyResult result = payService.wxPayService(null).parseOrderNotifyResult(xmlData);
            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                payService.interrogationPaySuccess(Long.parseLong(result.getOutTradeNo()), result.getTransactionId());
            }
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }

    @PostMapping(value = {"/prescriptionNotify/{source}","/prescriptionNotify"})
    public String prescriptionNotify(@PathVariable(value = "source",required = false) Integer source, @RequestBody String xmlData) {
        log.info("prescriptionNotify来自微信支付的回调:{},{}", xmlData, source);
        try {
            Pharmacy pharmacy = null;
            if (source != null) {
                pharmacy = pharmacyService.getBySource(source);
            }
            WxPayOrderNotifyResult result = payService.wxPayService(pharmacy).parseOrderNotifyResult(xmlData);
            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                log.info("等待进入处方微信支付完成回调");
                synchronized (lock) {
                    log.info("进入处方微信支付完成回调");
                    payService.prescriptionPaySuccess(result.getOutTradeNo(), result.getTransactionId());
                }
                log.info("完成进入处方微信支付完成回调");
            }
            //异步处理发票发送
            new Thread(()->{
                InvoiceDataDTO invoiceDataDTO = new InvoiceDataDTO();
                invoiceDataDTO.setSendType(InvoiceDataDTO.FP_QIANBAISUI);
                invoiceDataDTO.setHuameiOrderId(result.getOutTradeNo());
                invoiceDataService.notificationInvoices(invoiceDataDTO);
            }).start();
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }

    @PostMapping(value = {"/prescriptionNotifyH5/{source}","/prescriptionNotifyH5"})
    public String prescriptionNotifyH5(@PathVariable(value = "source",required = false) Integer source, @RequestBody String xmlData) {
        log.info("prescriptionNotifyH5来自微信支付的回调:{},{}", xmlData, source);
        try {
            Pharmacy pharmacy = null;
            if (source != null) {
                pharmacy = pharmacyService.getBySource(source);
            }
            WxPayService wxPayService = payService.wxPayService(pharmacy);
            WxPayOrderNotifyResult result = WxPayOrderNotifyResult.fromXML(xmlData);

            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                log.info("等待进入处方微信支付完成回调");
                synchronized (lock) {
                    log.info("进入处方微信支付完成回调");
                    payService.prescriptionPaySuccess(result.getOutTradeNo(), result.getTransactionId());
                }
                log.info("完成进入处方微信支付完成回调");
            }
            //异步处理发票发送
            new Thread(()->{
                InvoiceDataDTO invoiceDataDTO = new InvoiceDataDTO();
                invoiceDataDTO.setSendType(InvoiceDataDTO.FP_QIANBAISUI);
                invoiceDataDTO.setHuameiOrderId(result.getOutTradeNo());
                invoiceDataService.notificationInvoices(invoiceDataDTO);
            }).start();
            return WxPayNotifyResponse.success("成功");
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }

    @PostMapping(value = {"/qianbsShopNotify/{source}","/qianbsShopNotify"})
    public String qianbsShopNotify(@PathVariable(value = "source",required = false) Integer source, @RequestBody String xmlData) {
        log.info("qianbsShopNotify来自微信支付的回调:{},{}", xmlData, source);
        try {
            Pharmacy pharmacy = null;
            if (source != null) {
                pharmacy = pharmacyService.getBySource(source);
            }
            WxPayOrderNotifyResult result = payService.wxPayService(pharmacy).parseOrderNotifyResult(xmlData);
            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                synchronized (lock) {
                    log.info("进入仟佰岁商城微信支付完成回调");
                    payService.shopPaySuccess(result.getOutTradeNo(), result.getTransactionId());
                }
            }
            //异步处理发票发送
            new Thread(()->{
                InvoiceDataDTO invoiceDataDTO = new InvoiceDataDTO();
                invoiceDataDTO.setSendType(InvoiceDataDTO.FP_QIANBAISUI);
                invoiceDataDTO.setHuameiOrderId(result.getOutTradeNo());
                invoiceDataService.notificationInvoices(invoiceDataDTO);
            }).start();
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }


    @PostMapping(value = {"/shuwkShopNotifyUrl"})
    public String shuwkShopNotifyUrl(@RequestBody String xmlData) {
        log.info("shuwkShopNotifyUrl来自微信支付的回调:{},{}", xmlData);
        try {
            Pharmacy pharmacy = null;
            WxPayOrderNotifyResult result = payService.wxPayService(pharmacy).parseOrderNotifyResult(xmlData);
            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                synchronized (lock) {
                    log.info("进入数维康渠道微信支付完成回调");
                    payService.shopPaySuccess(result.getOutTradeNo(), result.getTransactionId());
                }
            }
            //异步处理发票发送
            new Thread(()->{
                InvoiceDataDTO invoiceDataDTO = new InvoiceDataDTO();
                invoiceDataDTO.setSendType(InvoiceDataDTO.FP_SWKFQ);
                invoiceDataDTO.setHuameiOrderId(result.getOutTradeNo());
                invoiceDataService.notificationInvoices(invoiceDataDTO);
            }).start();
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }

    @PostMapping("/optometryNotify")
    public String optometryNotify(@RequestBody String xmlData) {
        log.info("眼科支付:来自微信支付的回调:{}", xmlData);
        try {
            WxPayOrderNotifyResult result = payService.wxPayService(null).parseOrderNotifyResult(xmlData);
            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                payService.optometryPaySuccessCall(Long.parseLong(result.getOutTradeNo()), result.getTransactionId());
            }
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }



    @PostMapping("/taiKangOrderNotify")
    public String taiKangOrderNotify(@RequestBody String xmlData) {
        log.info("泰康回调:来自微信支付的回调:{}", xmlData);
        try {
            WxPayOrderNotifyResult result = payService.wxPayService(null).parseOrderNotifyResult(xmlData);
            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                payService.taiKangPaySuccessCall(Long.parseLong(result.getOutTradeNo()), result.getTransactionId());
                log.info("泰康回调数据");
            }else if ("FAIL".equals(result.getReturnCode())){
                TaiKangPayOrder payOrder = taiKangPayService.getById(Long.parseLong(result.getOutTradeNo()));
                payOrder.setStatus(3);
                taiKangPayService.updateById(payOrder);
            }
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }
    @PostMapping("/externalAppPayCallback")
    public String externalAppPayCallback(@RequestBody String xmlData) {
        log.info("统一微信支付回调:{}", xmlData);
        try {
            WxPayOrderNotifyResult result = payService.wxPayService(null).parseOrderNotifyResult(xmlData);
            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                payService.externalAppPaySuccessCall(Long.parseLong(result.getOutTradeNo()),ztshopCallbackHost);
                log.info("统一微信支付回调数据");
            }
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }

    @PostMapping("/guanWangOrderNotify")
    public String guanWangOrderNotify(@RequestBody String xmlData) {
        log.info("官网回调:来自微信支付的回调:{}", xmlData);
        try {
            WxPayOrderNotifyResult result = payService.wxPayService(null).parseOrderNotifyResult(xmlData);
            log.info("来自微信支付的回调:{}", result);
            // 支付返回信息
            if ("SUCCESS".equals(result.getReturnCode())) {
                payService.guanWangPaySuccessCall(Long.parseLong(result.getOutTradeNo()), result.getTransactionId());
                log.info("官网回调数据");
            }else if ("FAIL".equals(result.getReturnCode())){
                TaiKangPayOrder payOrder = taiKangPayService.getById(Long.parseLong(result.getOutTradeNo()));
                payOrder.setStatus(3);
                taiKangPayService.updateById(payOrder);
            }
            return WxPayNotifyResponse.success("成功");
        } catch (WxPayException e) {
            log.error(e.getMessage(), e);
            return WxPayNotifyResponse.fail("失败");
        }
    }
    /**
     * 小程序等支付完成后修改订单状态
     */
    @PostMapping(value = "/paySuccess/{type}")
    public Result<?> doPayResult(@PathVariable("type") String type, @RequestBody PaySuccessDTO dto) {
        log.info("paySuccess:" + dto);
        if ("interrogation".equals(type)) {
            return payService.interrogationPaySuccess(dto.getId(), dto.getTransactionId());
        } else if ("prescription".equals(type)) {
            log.info("等待进入处方支付完成回调");
            synchronized (lock) {
                log.info("进入处方支付完成回调");
                payService.prescriptionPaySuccess(dto.getId());
            }
            log.info("完成进入处方支付完成回调");
            return Result.OK();
        }
        return Result.error("请求路径错误。不存在的订单类型");
    }

    /**
     * 管理员申请退款
     */
    @PostMapping("/refund/{type}")
    public Result<?> refund(@PathVariable("type") String type,
                            @RequestBody PayRequestDTO dto) {
        log.info("微信支付退款请求:{},{}", type, dto.getId());
        if (nextRefundTime >= System.currentTimeMillis()) {
            return Result.error("不可频繁调用！");
        }
        nextRefundTime = System.currentTimeMillis() + REFUND_TIME_INTERVAL;

        if ("interrogation".equals(type)) {
            QuoteInterrogation interrogation = quoteInterrogationService.getById(dto.getId());
            if (interrogation == null) {
                // 非正常请求，发送短信提醒
                ChuanglanUtil.sendSMSByPhone("收到异常退款请求！", "18230271267");
                ChuanglanUtil.sendSMSByPhone("收到异常退款请求！", "18515373231");
                // 接口冻结一段时间
                nextRefundTime = System.currentTimeMillis() + REFUND_TIME_INTERVAL * 10;
                return Result.error("系统异常");
            }
            if (interrogation.getMType() != ConstantUtil.QUOTE_INTERROGATION_M_STATUS_PAID) {
                return Result.error("问诊单状态不可退款！请刷新页面后再试！");
            }
            Person person = personService.getById(interrogation.getPersonId());
            interrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_ADMIN_CANCEL);
            interrogation.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_REFUND);
            quoteInterrogationService.updateById(interrogation);
            return payService.refund(interrogation, person);

        }
        return Result.error("退款类型无效");
    }

    /**
     * 退款回调
     *
     * @param xmlData
     * @return
     */
    @PostMapping(value = "/refundNotify/{type}")
    public String refundNotify(@PathVariable("type") String type,
                               @RequestBody String xmlData) {
        if ("interrogation".equals(type)) {

        }
        log.info("退款远程回调:{}", xmlData);
        try {
            WxPayRefundNotifyResult result = payService.wxPayService(null).parseRefundNotifyResult(xmlData);
            if ("SUCCESS".equals(result.getReturnCode())) {
                QuoteInterrogation interrogation = quoteInterrogationService.getByTransactionId(result.getReqInfo().getTransactionId());
                interrogation.setUpdateTime(new Date());
                quoteInterrogationService.updateById(interrogation);
            }

            // 必须要返回 SUCCESS 不过有 WxPayNotifyResponse 给整合成了 xml了
            return WxPayNotifyResponse.success("成功");
        } catch (Exception e) {
            return WxPayNotifyResponse.fail("失败");
        }
    }

    /**
     * 线上退款回调
     * @param xmlData
     * @return
     */
    @PostMapping(value = "/onlineRefundNotifyUrl/{type}")
    public String onlineRefundNotifyUrl(@PathVariable("type") String type,
                               @RequestBody String xmlData) {
        log.info("线上退款回调:{}", xmlData);
        try {
            Pharmacy pharmacy = pharmacyService.getQianbs();
            WxPayRefundNotifyResult result = payService.wxPayService(pharmacy).parseRefundNotifyResult(xmlData);
            if ("SUCCESS".equals(result.getReturnCode())) {
                weChatPayService.onlineRefundLogic(result.getReqInfo().getTransactionId(),type);
            }
            return WxPayNotifyResponse.success("成功");
        } catch (Exception e) {
            return WxPayNotifyResponse.fail("失败");
        }
    }



    @PostMapping(value = "/taiKangRefund/{taiKangOrder}")
    public Result<?> taiKangRefund(@PathVariable("taiKangOrder") String taiKangOrder){
        log.info("泰康退款:{}", taiKangOrder);
        if (nextRefundTime >= System.currentTimeMillis()) {
            return Result.error("不可频繁调用！");
        }
        nextRefundTime = System.currentTimeMillis() + REFUND_TIME_INTERVAL;
        return weChatPayService.taiKangRefund(taiKangOrder);
    }

    @PostMapping(value = "/taiKangRefundNotifyUrl")
    public String taiKangRefundNotifyUrl(@RequestBody String xmlData){
        log.info("泰康退款回调:{}", xmlData);
        try {
            WxPayRefundNotifyResult result = payService.wxPayService(null).parseRefundNotifyResult(xmlData);
            if ("SUCCESS".equals(result.getReturnCode())) {
                weChatPayService.taiKangRefundNotifyUrl(result.getReqInfo());
            }
            return WxPayNotifyResponse.success("成功");
        } catch (Exception e) {
            return WxPayNotifyResponse.fail("失败");
        }
    }

}
