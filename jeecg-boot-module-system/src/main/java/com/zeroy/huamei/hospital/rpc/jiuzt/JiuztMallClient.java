package com.zeroy.huamei.hospital.rpc.jiuzt;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescription;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescriptionSku;
import com.zeroy.huamei.hospital.rpc.jiuzt.query.*;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.rpc.jiuzt.util.HttpsUtil;
import com.zeroy.huamei.hospital.jiuzt.order.entity.JiuztOrder;
import com.zeroy.huamei.hospital.rpc.jiuzt.dto.InteractParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author lty
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JiuztMallClient {

    private final IRequestLogService requestLogService;

    @Value("${jiuzt.base-url}")
    private String BASE_URL;
    private final String SUCCESS_KEY = "success";
    /**
     * 1.生成公钥接口 URL
     */
    private final String GET_PUBLIC_KEY_URL = "cryption/getPublicKey";
    /**
     * 2.保存处方信息接口 URL
     */
    private final String SAVE_PRESCRIPTION_INFO_URL = "prescription/savePrescriptionInfo";
    /**
     * 3.1.开放商城三方渠道跳转链接（确认订单页）接口 URL
     */
    private final String GET_ORDER_CONFIRM_LINK_URL = "auth/thirdUnionLink";
    /**
     * 3.2.开放商城三方渠道跳转链接（订单列表）接口 URL
     */
    private final String GET_ORDER_LIST_LINK_URL = "auth/thirdUnionLink";
    /**
     * 3.3.开放商城三方渠道跳转链接（订单详情）接口 URL
     */
    private final String GET_ORDER_DETAIL_LINK_URL = "auth/thirdUnionLink";
    /**
     * 4.1.获取订单详情（小程序支付用于验证订单状态）接口 URL
     */
    private final String GET_ORDER_DETAIL_URL = "order/getOrderDetail";
    /**
     * 4.2.查询订单详情接口 URL
     */
    private final String QUERY_ORDER_URL = "order/queryOrder";
    /**
     * 5.查询标品接口 URL
     */
    private final String GET_SPU_URL = "item/spu-query";
    /**
     * 6.查询商品接口 URL
     */
    private final String GET_SKU_URL = "item/sku-query";
    /**
     * 7.生成签名接口 URL
     */
    //private final String GET_MD5_SIGN_URL = "auth/getMd5Sign";

    /**
     * 1.生成公钥
     */
    public String getPublicKey() {
        // 构建参数
        JSONObject param = new JSONObject();
        param.put("appKey", ConstantUtil.JIUZT_APP_KEY);
        log.info("九州通接口：生成公钥参数：{}", param.toJSONString());
        // 拼接url
        String url = BASE_URL + GET_PUBLIC_KEY_URL;
        // 发起请求
        JSONObject result = HttpsUtil.httpsPostJson(url, param);
        // 保存请求日志
        requestLogService.saveLog(url, param.toJSONString(), result);
        // 数据处理
        log.info("九州通接口：生成公钥返回：{}", result.toJSONString());
        if (result.getBoolean(SUCCESS_KEY)) {
            return result.getString("data");
        } else {
            log.error("获取公钥失败：{}", result.toJSONString());
            return null;
        }
    }

    /**
     * 2.保存处方信息
     */
    public JiuztPrescription savePrescriptionInfo(PrescriptionQuery prescription) {
        // 构建参数
        InteractParam param = new InteractParam(prescription.getSavePatientInfoRequest().getPhone(), System.currentTimeMillis());
        log.info("九州通接口：保存处方信息参数：{}", param.constructParam(prescription).toJSONString());
        // 拼接url
        String url = BASE_URL + SAVE_PRESCRIPTION_INFO_URL;
        // 发起请求
        JSONObject result = HttpsUtil.httpsPostJson(url, param.constructParam(prescription));
        // 保存请求日志
        requestLogService.saveLog(url, param.constructParam(prescription).toJSONString(), result);
        log.info("九州通接口：保存处方信息返回：{}", result.toJSONString());
        // 数据处理
        if (result.getBoolean(SUCCESS_KEY)) {
            log.info(result.toJSONString());
            try {
                JSONObject data = result.getJSONObject("data");
                JiuztPrescription p = new JiuztPrescription();
                p.setPatientId(data.getInteger("patientId"));
                p.setPrescriptionImageUrl(data.getString("prescriptionImageUrl"));
                p.setJztClaimNo(data.getString("jztClaimNo"));
                return p;
            } catch (NullPointerException e) {
                log.error("九州通保存处方信息返回信息解析异常：{}", result);
            }
        } else {
            log.error(result.toJSONString());
        }
        return null;
    }

    /**
     * 3.1.开放商城三方渠道跳转链接（确认订单页）
     */
    public String getOrderConfirmLink(ThirdUnionLinkQuery thirdUnionLink, String phone) {
        // 构建参数
        InteractParam param = new InteractParam(phone, System.currentTimeMillis());
        log.info("九州通接口：开放商城三方渠道跳转链接（确认订单页）参数：{}", param.constructParam(thirdUnionLink).toJSONString());
        // 拼接url
        String url = BASE_URL + GET_ORDER_CONFIRM_LINK_URL;
        // 发起请求
        JSONObject result = HttpsUtil.httpsPostJson(url, param.constructParam(thirdUnionLink));
        // 保存请求日志
        requestLogService.saveLog(url, param.constructParam(thirdUnionLink).toJSONString(), result);
        log.info("九州通接口：开放商城三方渠道跳转链接（确认订单页）返回：{}", result.toJSONString());
        // 数据处理
        if (result.getBoolean(SUCCESS_KEY)) {
            log.info(result.toJSONString());
            try {
                return result.getJSONObject("data").getString("thirdUnionLinkUrl");
            } catch (NullPointerException e) {
                log.error("九州通接口：开放商城三方渠道跳转链接（确认订单页）返回信息解析异常：{}", result);
            }
        } else {
            log.error(result.toJSONString());
        }
        return null;
    }

    /**
     * 3.2.开放商城三方渠道跳转链接（订单列表）
     */
    public void getOrderListLink() {
        // 构建参数
        InteractParam param = new InteractParam("17807020811", System.currentTimeMillis());
        ThirdUnionLinkQuery thirdUnionLink = ThirdUnionLinkQuery.mockThirdUnionLinkQuery();
        log.info(param.constructParam(thirdUnionLink).toJSONString());
        // 拼接url
        String url = BASE_URL + GET_ORDER_LIST_LINK_URL;
        // 发起请求
        JSONObject result = HttpsUtil.httpsPostJson(url, param.constructParam(thirdUnionLink));
        // 保存请求日志
        requestLogService.saveLog(url, param.constructParam(thirdUnionLink).toJSONString(), result);
        // 数据处理
        if (result.getBoolean(SUCCESS_KEY)) {
            log.info(result.toJSONString());
        } else {
            log.error(result.toJSONString());
        }
    }

    /**
     * 3.3.开放商城三方渠道跳转链接（订单详情）
     */
    public void getOrderDetailLink() {
        // 构建参数
        InteractParam param = new InteractParam("17807020811", System.currentTimeMillis());
        ThirdUnionLinkQuery thirdUnionLink = ThirdUnionLinkQuery.mockThirdUnionLinkQuery();
        log.info(param.constructParam(thirdUnionLink).toJSONString());
        // 拼接url
        String url = BASE_URL + GET_ORDER_DETAIL_LINK_URL;
        // 发起请求
        JSONObject result = HttpsUtil.httpsPostJson(url, param.constructParam(thirdUnionLink));
        // 保存请求日志
        requestLogService.saveLog(url, param.constructParam(thirdUnionLink).toJSONString(), result);
        // 数据处理
        if (result.getBoolean(SUCCESS_KEY)) {
            log.info(result.toJSONString());
        } else {
            log.error(result.toJSONString());
        }
    }

    /**
     * 4.1.获取订单详情（小程序支付用于验证订单状态）
     */
    public JiuztOrder getOrderDetail(OrderDetailQuery orderDetail, String phone) {
        // 构建参数
        InteractParam param = new InteractParam(phone, System.currentTimeMillis());
        log.info("九州通接口：获取订单详情（小程序支付用于验证订单状态）：{}", param.constructParam(orderDetail).toJSONString());
        // 拼接url
        String url = BASE_URL + GET_ORDER_DETAIL_URL;
        // 发起请求
        JSONObject result = HttpsUtil.httpsPostJson(url, param.constructParam(orderDetail));
        // 保存请求日志
        requestLogService.saveLog(url, param.constructParam(orderDetail).toJSONString(), result);
        log.info("九州通接口：获取订单详情（小程序支付用于验证订单状态）：{}", result.toJSONString());
        // 数据处理
        if (result.getBoolean(SUCCESS_KEY)) {
            log.info(result.toJSONString());
            try {
                JiuztOrder order = new JiuztOrder();
                order.setStatus(result.getJSONObject("data").getInteger("thirdOrderPayStatus"));
                order.setAmount(result.getJSONObject("data").getBigDecimal("orderAmount"));
                return order;
            } catch (NullPointerException e) {
                log.error("九州通接口：获取订单详情（小程序支付用于验证订单状态）返回信息解析异常：{}", result);
            }
        } else {
            log.error(result.toJSONString());
        }
        return null;
    }

    /**
     * 4.2.查询订单详情
     */
    public JiuztOrder queryOrder(String orderNumber) {
        // 构建参数
        InteractParam param = new InteractParam(null, System.currentTimeMillis());
        JSONObject queryOrderParam = new JSONObject();
        queryOrderParam.put("orderNumber",orderNumber);

        log.info("九州通接口：查询订单详情：{}", param.constructParam(queryOrderParam).toJSONString());
        // 拼接url
        String url = BASE_URL + QUERY_ORDER_URL;
        // 发起请求
        JSONObject result = HttpsUtil.httpsPostJson(url, param.constructParam(queryOrderParam));
        // 保存请求日志
        requestLogService.saveLog(url, param.constructParam(queryOrderParam).toJSONString(), result);
        log.info("九州通接口：查询订单详情：{}", result.toJSONString());
        // 数据处理
        if (result.getBoolean(SUCCESS_KEY)) {
            log.info(result.toJSONString());
            try {
                JiuztOrder order = new JiuztOrder();
                //订单状态: 1010=待支付; 1020=已支付; 1030=待确认; 1031=已确认; 1040=待审核; 1050=待发货; 1060=已发货; 1070=已签收; 1999=已完成; 9000=已关闭
                order.setStatus(result.getJSONObject("data").getInteger("orderStatus"));
                order.setAmount(result.getJSONObject("data").getBigDecimal("itemTotalAmount"));
                order.setPaymentTime(result.getJSONObject("data").getDate("paymentTime"));
                return order;
            } catch (NullPointerException e) {
                log.error("九州通接口：查询订单详情返回信息解析异常：{}", result);
            }
        } else {
            log.error(result.toJSONString());
        }
        return null;
    }

    /**
     * 5.查询标品
     */
    public List<CodexJiuzt> getSpu(SpuQuery spu) {
        // 构建参数
        InteractParam param = new InteractParam(null, System.currentTimeMillis());
        // 拼接url
        log.info("九州通接口：查询标品参数：{}", param.constructParam(spu).toJSONString());
        String url = BASE_URL + GET_SPU_URL;
        // 发起请求
        JSONObject requestResult = HttpsUtil.httpsPostJson(url, param.constructParam(spu));
        // 保存请求日志
        requestLogService.saveLog(url, param.constructParam(spu).toJSONString(), requestResult);
        log.info("九州通接口：查询标品返回：{}", requestResult.toJSONString());
        // 数据处理
        if (requestResult.getBoolean(SUCCESS_KEY)) {
            log.info(requestResult.toJSONString());
            try {
                JSONObject data = requestResult.getJSONObject("data");
                JSONArray array = data.getJSONArray("list");

                List<CodexJiuzt> result = new ArrayList<>();
                for (int i = 0; i < array.size(); i++) {
                    result.add(new CodexJiuzt(array.getJSONObject(i)));
                }
                return result;
            } catch (NullPointerException e) {
                log.error("九州通接口：获取订单详情（小程序支付用于验证订单状态）返回信息解析异常：{}", requestResult);
            }
        } else {
            log.error(requestResult.toJSONString());
        }
        return null;
    }

    /**
     * 6.查询商品
     */
    public JiuztPrescription getSku(List<CodexJiuzt> codex) {
        // 构建参数
        InteractParam param = new InteractParam(null, System.currentTimeMillis());
        SkuQuery skuQuery = new SkuQuery(codex);
        log.info("九州通接口：查询商品参数：{}", param.constructParam(skuQuery).toJSONString());
        // 拼接url
        String url = BASE_URL + GET_SKU_URL;
        // 发起请求
        JSONObject result = HttpsUtil.httpsPostJson(url, param.constructParam(skuQuery));
        // 保存请求日志
        requestLogService.saveLog(url, param.constructParam(skuQuery).toJSONString(), result);
        log.info("九州通接口：查询商品返回：{}", result.toJSONString());
        // 数据处理
        if (result.getBoolean(SUCCESS_KEY)) {
            log.info(result.toJSONString());
            try {
                JiuztPrescription prescription = new JiuztPrescription();

                List<JiuztPrescriptionSku> list = new ArrayList<>();
                JSONArray consultList = result.getJSONObject("data").getJSONArray("consultList");
                for (int i = 0; i < consultList.size(); i++) {
                    JSONObject consult = consultList.getJSONObject(i);
                    if (StrUtil.isEmpty(prescription.getMerchantShopId())
                            && StrUtil.isNotEmpty(consult.getString("merchantShopId"))) {
                        prescription.setMerchantShopId(consult.getString("merchantShopId"));
                        prescription.setMerchantShopLogo(consult.getString("merchantLogo"));
                        prescription.setMerchantName(consult.getString("merchantName"));
                    }
                    list.add(new JiuztPrescriptionSku(consult));
                }
                prescription.setSkus(list);
                return prescription;
            } catch (NullPointerException e) {
                log.error("九州通保存处方信息返回信息解析异常：{}", result);
            }
        } else {
            log.error(result.toJSONString());
        }
        return null;
    }

    /**
     * 7.生成签名
     */
    //@Override
    //public void getMd5Sign() {
    //    // 构建参数
    //    JSONObject param = new JSONObject();
    //    param.put("appKey", ConstantUtil.JIUZT_APP_KEY);
    //    param.put("mobile", "17807020811");
    //    param.put("time", 1660181625486L);
    //    // 拼接url
    //    String url = BASE_URL + GET_MD5_SIGN_URL;
    //    // 发起请求
    //    JSONObject result = HttpsUtil.httpsPostJson(url, param);
    //    // 保存请求日志
    //    requestLogService.saveLog(url, param.toJSONString(), result);
    //    // 数据处理
    //    if (result.getBoolean(SUCCESS_KEY)) {
    //        log.info(result.toJSONString());
    //    } else {
    //        log.error(result.toJSONString());
    //    }
    //}
}
