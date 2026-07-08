package com.zeroy.huamei.hospital.rpc.jingDong;

import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.express.entity.ExpressConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.prescription.dto.ItemsDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.dto.CheckDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.dto.CreateOrderDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.dto.PreCheckDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.util.SignUtil;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.shop.entity.OrderAddress;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.aspect.annotation.TYSendMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.OffsetTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

@Slf4j
@Service
@RequiredArgsConstructor
public class JDClient {

    @Value("${jd.api-host}")
    private String jdApiHost;
    private final String PRE_CHECK_PATH = "/ecap/v1/orders/precheck";
    private final String CREATE_ORDER_PATH = "/ecap/v1/orders/create";
    //private final String SUBSCRIBE_TRACE_PATH = "/ecap/v1/orders/trace/subscribe";
    private final String CANCEL_PATH = "/ecap/v1/orders/cancel";

    private final IRequestLogService requestLogService;

    private final String DOMAIN = "ECAP";
    //private final String DOMAIN = "HospitalExpressSolution";
    private final String METHOD = "POST";
    private final String ALGORITHM = "md5-salt";

    // 快递费用收取比例 1.072
    private final BigDecimal EXPRESS_AMOUNT_RATE = new BigDecimal("1.072");

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // 快递费用收取 = （京东预估费用+1）* 1.072
    public BigDecimal calcExpressAmount(BigDecimal expressAmount) {
        return expressAmount.add(BigDecimal.ONE).multiply(EXPRESS_AMOUNT_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    // 快递费用收取最新 = 【仟佰岁处方】+【健康商城-仟佰岁】京东快递快递去掉运费加成（原规则：运费固定+1元与总价7.2%加成），运费满7仟佰岁处方+商城 京东快递调整为满68元包邮9包邮，满66减10元，满33减5元。
    public  BigDecimal calcExpressAmountNew(BigDecimal expressAmount, BigDecimal goodsAmount) {
        BigDecimal freeShippingThreshold = new BigDecimal(68);
        BigDecimal discountThreshold1 = new BigDecimal(66);
        BigDecimal discountThreshold2 = new BigDecimal(33);
        if (goodsAmount.compareTo(freeShippingThreshold) >= 0) {
            // 若商品金额达到或超过68，则包邮
            return BigDecimal.ZERO;
        } else if (goodsAmount.compareTo(discountThreshold1) >= 0) {
            // 若商品金额大于等于66且小于79，则减免10元运费
            return expressAmount.add(BigDecimal.ONE).subtract(new BigDecimal(10)).setScale(2, RoundingMode.HALF_UP);
        } else if (goodsAmount.compareTo(discountThreshold2) >= 0) {
            // 若商品金额大于等于33且小于66，则减免5元运费
            return expressAmount.add(BigDecimal.ONE).subtract(new BigDecimal(5)).setScale(2, RoundingMode.HALF_UP);
        } else {
            // 其他情况保持原运费
            return expressAmount.add(BigDecimal.ONE).setScale(2, RoundingMode.HALF_UP);
        }
    }

    /**
     * 下单前置校验
     */
    public JSONObject preCheck(ExpressConfig expressConfig, Pharmacy pharmacy, PersonAddress personAddress,String typeLogistics) {
        PreCheckDTO dto = new PreCheckDTO(typeLogistics);
        dto.setSender(pharmacy);
        dto.setReceiver(personAddress);

        String appKey = expressConfig.getAppKey();
        String appSecret = expressConfig.getAppSecret();
        String accessToken = expressConfig.getAccessToken();

        String body = dto.bodyString();
        log.info("body:" + body);

        String timestamp = DATE_TIME_FORMATTER.format(LocalDateTime.now());
        String content = String.join("", new String[]{appSecret, "access_token", accessToken, "app_key", appKey, "method", PRE_CHECK_PATH, "param_json", body, "timestamp", timestamp, "v", "2.0", appSecret});

        try {
            String sign = SignUtil.sign(ALGORITHM, content.getBytes(UTF_8), appSecret.getBytes(UTF_8));
            Map<String, String> query = buildQueryMap(appKey, accessToken, timestamp, sign);
            String urlPath = jdApiHost + PRE_CHECK_PATH + "?" + SignUtil.httpBuildQuery(query);
            return post(urlPath, body);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 下单前置校验
     */
    public JSONObject preCheck(ExpressConfig expressConfig, Pharmacy pharmacy, OrderAddress personAddress, String typeLogistics) {
        PreCheckDTO dto = new PreCheckDTO(typeLogistics);
        dto.setSender(pharmacy);
        dto.setReceiver(personAddress);

        String appKey = expressConfig.getAppKey();
        String appSecret = expressConfig.getAppSecret();
        String accessToken = expressConfig.getAccessToken();

        String body = dto.bodyString();
        log.info("body:" + body);

        String timestamp = DATE_TIME_FORMATTER.format(LocalDateTime.now());
        String content = String.join("", new String[]{appSecret, "access_token", accessToken, "app_key", appKey, "method", PRE_CHECK_PATH, "param_json", body, "timestamp", timestamp, "v", "2.0", appSecret});

        try {
            String sign = SignUtil.sign(ALGORITHM, content.getBytes(UTF_8), appSecret.getBytes(UTF_8));
            Map<String, String> query = buildQueryMap(appKey, accessToken, timestamp, sign);
            String urlPath = jdApiHost + PRE_CHECK_PATH + "?" + SignUtil.httpBuildQuery(query);
            return post(urlPath, body);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 下单接口
     */
    @TYSendMessage(type = "JDWL")
    public JSONObject createOrder(ExpressConfig expressConfig,
                                  Pharmacy pharmacy,
                                  PersonAddress personAddress,
                                  String typeLogistics,
                                  List<ItemsDTO> goods){
        CreateOrderDTO dto = new CreateOrderDTO(typeLogistics, goods);
        dto.setSender(pharmacy);
        dto.setReceiver(personAddress);

        String appKey = expressConfig.getAppKey();
        String appSecret = expressConfig.getAppSecret();
        String accessToken = expressConfig.getAccessToken();

        String body = dto.bodyString();
        log.info("body:" + body);

        String timestamp = DATE_TIME_FORMATTER.format(LocalDateTime.now());
        String content = String.join("", new String[]{
                appSecret,
                "access_token", accessToken,
                "app_key", appKey,
                "method", CREATE_ORDER_PATH,
                "param_json", body,
                "timestamp", timestamp,
                "v", "2.0",
                appSecret});

        try {
            String sign = SignUtil.sign(ALGORITHM, content.getBytes(UTF_8), appSecret.getBytes(UTF_8));
            Map<String, String> query = buildQueryMap(appKey, accessToken, timestamp, sign);
            String urlPath = jdApiHost + CREATE_ORDER_PATH + "?" + SignUtil.httpBuildQuery(query);
            return post(urlPath, body);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }
        return null;
        //{
        //    "code": 0,
        //    "data": {
        //        "faceSheetResponse": {
        //            "faceSheetInfo": {
        //                "endSiteId": 866178,
        //                "endSiteName": "G北京盛和营业部",
        //                "road": "002",
        //                "startSiteId": 288402,
        //                "startSiteName": "◆北京兰华营业部"
        //            }
        //        },
        //        "freightPre": 12.0,
        //        "needRetry": false,
        //        "orderCode": "EOU0028977136559",
        //        "pickupPromiseTime": 1679922000000,
        //        "waybillCode": "JDVA19637168909"
        //    },
        //    "mills": 1054,
        //    "msg": "成功",
        //    "requestId": "5d22d7ae-b829-4fca-8d7c-08d8fcb4ce92",
        //    "success": true
        //}
    }

    /**
     * 下单接口
     */
    @TYSendMessage(type = "JDWL")
    public JSONObject createOrder(ExpressConfig expressConfig,
                                  Pharmacy pharmacy,
                                  OrderAddress orderAddress,
                                  String typeLogistics,
                                  List<ItemsDTO> goods){
        CreateOrderDTO dto = new CreateOrderDTO(typeLogistics, goods);
        dto.setSender(pharmacy);
        dto.setReceiver(orderAddress);

        String appKey = expressConfig.getAppKey();
        String appSecret = expressConfig.getAppSecret();
        String accessToken = expressConfig.getAccessToken();

        String body = dto.bodyString();
        log.info("body:" + body);

        String timestamp = DATE_TIME_FORMATTER.format(LocalDateTime.now());
        String content = String.join("", new String[]{
                appSecret,
                "access_token", accessToken,
                "app_key", appKey,
                "method", CREATE_ORDER_PATH,
                "param_json", body,
                "timestamp", timestamp,
                "v", "2.0",
                appSecret});

        try {
            String sign = SignUtil.sign(ALGORITHM, content.getBytes(UTF_8), appSecret.getBytes(UTF_8));
            Map<String, String> query = buildQueryMap(appKey, accessToken, timestamp, sign);
            String urlPath = jdApiHost + CREATE_ORDER_PATH + "?" + SignUtil.httpBuildQuery(query);
            return post(urlPath, body);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }
        return null;
        //{
        //    "code": 0,
        //    "data": {
        //        "faceSheetResponse": {
        //            "faceSheetInfo": {
        //                "endSiteId": 866178,
        //                "endSiteName": "G北京盛和营业部",
        //                "road": "002",
        //                "startSiteId": 288402,
        //                "startSiteName": "◆北京兰华营业部"
        //            }
        //        },
        //        "freightPre": 12.0,
        //        "needRetry": false,
        //        "orderCode": "EOU0028977136559",
        //        "pickupPromiseTime": 1679922000000,
        //        "waybillCode": "JDVA19637168909"
        //    },
        //    "mills": 1054,
        //    "msg": "成功",
        //    "requestId": "5d22d7ae-b829-4fca-8d7c-08d8fcb4ce92",
        //    "success": true
        //}
    }

    /**
     * 订单取消
     */
    public JSONObject cancel(ExpressConfig expressConfig, CheckDTO dto) {
        String appKey = expressConfig.getAppKey();
        String appSecret = expressConfig.getAppSecret();
        String accessToken = expressConfig.getAccessToken();

        String body = dto.bodyString();
        log.info("body:" + body);

        String timestamp = DATE_TIME_FORMATTER.format(LocalDateTime.now());
        String content = String.join("", new String[]{
                appSecret,
                "access_token", accessToken,
                "app_key", appKey,
                "method", CANCEL_PATH,
                "param_json", body,
                "timestamp", timestamp,
                "v", "2.0",
                appSecret});
        try {
            String sign = SignUtil.sign(ALGORITHM, content.getBytes(UTF_8), appSecret.getBytes(UTF_8));
            Map<String, String> query = buildQueryMap(appKey, accessToken, timestamp, sign);
            String urlPath = jdApiHost + CANCEL_PATH + "?" + SignUtil.httpBuildQuery(query);
            return post(urlPath, body);
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    ///**
    // * 订阅物流轨迹
    // */
    //public JSONObject subscribeTrace(ExpressConfig expressConfig, HuameiExpress express, String phone){
    //    SubscribeTraceDTO dto = new SubscribeTraceDTO();
    //    dto.setOrderCode(express.getDeliveryOrderCode());
    //    dto.setWaybillCode(express.getDeliveryWaybillCode());
    //    String last4Mobile = phone.substring(phone.length() - 4);
    //    dto.setMobile(last4Mobile);
    //
    //    String appKey = expressConfig.getAppKey();
    //    String appSecret = expressConfig.getAppSecret();
    //    String accessToken = expressConfig.getAccessToken();
    //
    //    String body = dto.bodyString();
    //    log.info("body:" + body);
    //
    //    String timestamp = DATE_TIME_FORMATTER.format(LocalDateTime.now());
    //    String content = String.join("", new String[]{
    //            appSecret,
    //            "access_token", accessToken,
    //            "app_key", appKey,
    //            "method", SUBSCRIBE_TRACE_PATH,
    //            "param_json", body,
    //            "timestamp", timestamp,
    //            "v", "2.0",
    //            appSecret});
    //
    //    try {
    //        String sign = SignUtil.sign(ALGORITHM, content.getBytes(UTF_8), appSecret.getBytes(UTF_8));
    //        Map<String, String> query = buildQueryMap(appKey, accessToken, timestamp, sign);
    //        String urlPath = jdApiHost + SUBSCRIBE_TRACE_PATH + "?" + SignUtil.httpBuildQuery(query);
    //        return post(urlPath, body);
    //    } catch (GeneralSecurityException | IOException e) {
    //        e.printStackTrace();
    //    }
    //    return null;
    //}

    private Map<String, String> buildQueryMap(String appKey, String accessToken, String timestamp, String sign) {
        Map<String, String> query = new HashMap<>();
        query.put("LOP-DN", DOMAIN);
        query.put("app_key", appKey);
        query.put("access_token", accessToken);
        query.put("timestamp", timestamp);
        query.put("v", "2.0");
        query.put("sign", sign);
        query.put("algorithm", ALGORITHM);
        return query;
    }


    private JSONObject post(String urlPath, String body) throws IOException {
        URL url = new URL(urlPath);
        int offset = OffsetTime.now().getOffset().getTotalSeconds() / 3600;
        Map<String, String> headers = new HashMap<>();
        headers.put("lop-tz", String.valueOf(offset));
        headers.put("User-Agent", "lop-http/java");

        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(METHOD);
            connection.setDoInput(true);
            connection.setDoOutput(true);
            for (Map.Entry<String, String> header : headers.entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }

            try (OutputStream outputStream = connection.getOutputStream()) {
                outputStream.write(body.getBytes(UTF_8));
            }

            try (InputStream inputStream = connection.getInputStream()) {
                String str = new String(SignUtil.readAllBytes(inputStream), UTF_8);
                requestLogService.saveJDLog(urlPath, body, str, true);
                log.info(str);
                return JSONObject.parseObject(str);


            } catch (IOException e) {
                try (InputStream errorStream = connection.getErrorStream()) {
                    String str = new String(SignUtil.readAllBytes(errorStream), UTF_8);
                    requestLogService.saveJDLog(urlPath, body, str, false);
                    log.info(str);
                }
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
        return null;
    }
}
