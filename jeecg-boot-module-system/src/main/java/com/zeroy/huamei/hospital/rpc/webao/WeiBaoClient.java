package com.zeroy.huamei.hospital.rpc.webao;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.zeroy.huamei.common.AddressUtil;
import com.zeroy.huamei.common.BaiduApiUtil;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoTemp;
import com.zeroy.huamei.hospital.codex.mapper.CodexWeibaoMapper;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoTempService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.mapper.HuameiOrderMapper;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.UnifiedOrderDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.WeiBaoBaseDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.WeiBaoCreateOrderDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.*;
import com.zeroy.huamei.hospital.rpc.webao.dto.sub.DeliveryAddressDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.sub.MerchantDTO;
import com.zeroy.huamei.hospital.rpc.webao.util.SignKit;
import com.zeroy.huamei.hospital.rpc.webao.util.SignUtil;
import com.zeroy.huamei.hospital.rpc.webao.util.WeBaoAesUtil;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAudit;
import com.zeroy.huamei.hospital.thirdParty.shopAudit.service.ShopAuditService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoOrder;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoShop;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoOrderService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoShopService;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.service.IOrderAddressService;
import com.zeroy.huamei.shop.service.IOrderGoodsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class WeiBaoClient {

    private final IRequestLogService requestLogService;
    private final ICodexWeibaoTempService codexWeibaoTempService;
    private final ICodexBaseService codexBaseService;
    private final IWeibaoShopService weibaoShopService;
    private final IWeibaoOrderService weibaoOrderService;
    private final CodexWeibaoMapper codexWeibaoMapper;
    private final IOrderGoodsService orderGoodsService;
    private final IOrderAddressService orderAddressService;
    private final HuameiOrderMapper huameiOrderMapper;
    private final IPrescriptionService prescriptionService;
    private final IPersonAddressService personAddressService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final ShopAuditService shopAuditService;

    @Value("${domainUrl}")
    private String domainUrl;

    @Value("${webao.url}")
    private String host = "https://api.weibaokangjian.com/open";
    @Value("${webao.pay-url}")
    private String payHost = "https://api.weibaokangjian.com/payCenter/payOrder/unifiedOrder";
    @Value("${webao.app-key}")
    private String appKey = "3e0f3646737249408072200f57e44d33";
    @Value("${webao.app-secret}")
    private String appSecret = "LuB86GDpg+AdUdyIEPNVmfum2hqC6Hlb4PjcNM2embQ=";
    @Value("${webao.api-key}")
    private String apiKey = "6B32653A28DC7440E44245588A784D95";

    private final String SHOP_URL = "/nearby/shops/v1";
    private final String SEARCH_URL = "/product/search/v1";
    private final String DETAIL_URL = "/product/detail/v1";
    private final String STOCK_URL = "/product/stock/v1";
    private final String CREATE_ORDER_URL = "/order/create/v1";
    private final String CONFIRM_ORDER_URL = "/order/confirm/v1";

    /**
     * 查询附近门店
     *
     * 火星坐标（gcj02），即高德地图、腾讯地图和MapABC等地图使用的坐标
     * @param lng 经度
     * @param lat 纬度
     */
    public List<WeiBaoShopRespDTO> shop(String lng,
                                        String lat) throws Exception {
        BaiduApiUtil.Address address = BaiduApiUtil.convert(lng, lat);

        WeiBaoBaseDTO req = new WeiBaoBaseDTO(appKey);

        JSONObject param = new JSONObject();
        param.put("longitude", address.x);
        param.put("latitude", address.y);
        param.put("cityName", AddressUtil.city(TencentApiUtil.address(lng, lat)));
        String dataJson = param.toJSONString();
        String data = WeBaoAesUtil.encryptAes(apiKey, dataJson);
        TreeMap<String, Object> map = new TreeMap<>();
        map.put("appKey", req.getAppKey());
        map.put("timestamp", req.getTimestamp());
        map.put("data", data);
        String paramsString = SignUtil.getParamsString(map);
        String sign = SignUtil.sign(paramsString, appSecret);
        req.setSign(sign);
        req.setData(data);

        log.info("url:{}", host + SHOP_URL);
        log.info("body : {}", dataJson);
        log.info("body : {}", req);
        String resp = HttpUtil.post(host + SHOP_URL, req.toString());
        log.info("resp:{}", resp);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            requestLogService.saveWeiBao(host + SHOP_URL, req.toString(), resp, false);
            log.error("调用微保查询附近门店接口失败，{}", resp);
            throw new Exception("调用微保查询附近门店接口失败");
        }
        JSONObject response = JSON.parseObject(resp);
        if (response.getIntValue("code") != 200) {
            requestLogService.saveWeiBao(host + SHOP_URL, req.toString(), resp, false);
            log.error("调用微保查询附近门店接口失败，{}", resp);
            throw new Exception("调用微保查询附近门店接口失败");
        }
        requestLogService.saveWeiBao(host + SHOP_URL, req.toString(), resp, true);
        log.info("调用微保查询附近门店接口成功，{}", resp);

        JSONArray array = response.getJSONArray("data");
        log.info("array:{}", array.toJSONString());
        List<WeiBaoShopRespDTO> result = JSONArray.parseArray(array.toJSONString(), WeiBaoShopRespDTO.class);
        List<WeibaoShop> shops = result.stream().map(WeibaoShop::new).collect(Collectors.toList());
        weibaoShopService.saveShop(shops);
        log.info("result:{}", result.size());
        // 优化版本：批量查询审核记录
        List<WeiBaoShopRespDTO> resultNew = new ArrayList<>();
        for(WeiBaoShopRespDTO weiBaoShopRespDTO : result) {
            List<ShopAudit> shopAudits = shopAuditService.list(new LambdaQueryWrapper<ShopAudit>()
                    .eq(ShopAudit::getPharmacyId, weiBaoShopRespDTO.getShopId() + "_" + weiBaoShopRespDTO.getMerchantId()));
            if (shopAudits.size() > 0) {
                ShopAudit shopAudit = shopAudits.get(0);
                if (shopAudit.getAuditStatus() != 2) {
                    weiBaoShopRespDTO.setQualification(shopAudit.getQualification());
                    resultNew.add(weiBaoShopRespDTO);
                }
            } else {
                resultNew.add(weiBaoShopRespDTO);
            }
        }
        return resultNew;
    }


    /**
     * 搜药接口-快递
     *
     * @param keyword 关键字，支持 药品名称、首字母拼音、全拼
     * @param merchantId    商户id
     * @param shopId    门店id
     * @param page    页码
     * @throws Exception
     */
    public List<CodexWeibaoTemp> search(String keyword,
                                        Long merchantId,
                                        Long shopId,
                                        Integer page,
                                        Integer pageSize) throws Exception {
        WeiBaoBaseDTO req = new WeiBaoBaseDTO(appKey);

        JSONObject param = new JSONObject();
        WeibaoShop weibaoShop = weibaoShopService.getByShopId(merchantId,shopId);
        if(weibaoShop != null){
            param.put("thirdOpenType", weibaoShop.getThirdOpenType());
        }
        param.put("keyword", keyword);
        param.put("merchantId", merchantId);
        param.put("shopId", shopId);
        param.put("page", page);
        param.put("pageSize", 10);
        String dataJson = param.toJSONString();
        String data = WeBaoAesUtil.encryptAes(apiKey, dataJson);
        TreeMap<String, Object> map = new TreeMap<>();
        map.put("appKey", req.getAppKey());
        map.put("timestamp", req.getTimestamp());
        map.put("data", data);
        String paramsString = SignUtil.getParamsString(map);
        String sign = SignUtil.sign(paramsString, appSecret);
        req.setSign(sign);
        req.setData(data);

        log.info("url:{}", host + SEARCH_URL);
        log.info("body : {}", dataJson);
        log.info("body : {}", req);
        String resp = HttpUtil.post(host + SEARCH_URL, req.toString());
        log.info("resp:{}", resp);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            requestLogService.saveWeiBao(host + SEARCH_URL, req.toString(), resp, false);
            log.error("调用微保搜药接口失败，{}", resp);
            throw new Exception("调用微保搜药接口失败");
        }
        JSONObject response = JSON.parseObject(resp);
        if (response.getIntValue("code") != 200) {
            requestLogService.saveWeiBao(host + SEARCH_URL, req.toString(), resp, false);
            log.error("调用微保搜药接口失败，{}", resp);
            throw new Exception("调用微保搜药接口失败");
        }
        requestLogService.saveWeiBao(host + SEARCH_URL, req.toString(), resp, true);
        log.info("调用微保搜药接口成功，{}", resp);

        JSONObject responseData = response.getJSONObject("data");

        String l = responseData.getString("list");
        if (StrUtil.isBlank(l) || "null".equals(l)) {
            log.info("调用微保搜药接口成功，没有查到药品");
            return new ArrayList<>();
        }
        JSONArray array = responseData.getJSONArray("list");
        List<WeiBaoSearchRespDTO> list = JSONArray.parseArray(array.toJSONString(), WeiBaoSearchRespDTO.class);
        List<CodexWeibaoTemp> result = list.stream().map(CodexWeibaoTemp::new).collect(Collectors.toList());
        for (CodexWeibaoTemp temp : result) {
            if(StringUtils.isNotBlank(temp.getApproveNumber())){
                if(temp.getApproveNumber().contains("械")){
                    temp.setMedicinalType(3);
                }
            }
            temp.setShopId(shopId);
            WeiBaoDetailJDRespDTO weiBaoDetailRespDTO = detailJD(String.valueOf(temp.getWeibaoId()),merchantId,shopId);
            temp.setProductCode(String.valueOf(weiBaoDetailRespDTO.getProductCode()));
            temp.setCommonName(weiBaoDetailRespDTO.getCommonName());
            temp.setBrandName(temp.getBrandName());
            temp.setApproveNumber(weiBaoDetailRespDTO.getApproveNumber());
            temp.setOtcMark(weiBaoDetailRespDTO.getOtcMark());
            temp.setOtcCanBuyFlag(weiBaoDetailRespDTO.getOtcCanBuyFlag());
            temp.setCountryCode(weiBaoDetailRespDTO.getCountryCode());
            temp.setSpecs(weiBaoDetailRespDTO.getSpecs());
            temp.setFactory(weiBaoDetailRespDTO.getFactory());
            temp.setPictures(weiBaoDetailRespDTO.getImages());
        }
        codexWeibaoTempService.saveTemp(result);
        return result;
    }


    /**
     * 商品详情
     */
    public WeiBaoDetailJDRespDTO detailJD(String productCode,
                              Long merchantId,
                              Long shopId) throws Exception {
        WeiBaoBaseDTO req = new WeiBaoBaseDTO(appKey);

        JSONObject param = new JSONObject();
        WeibaoShop weibaoShop = weibaoShopService.getByShopId(merchantId,shopId);
        if(weibaoShop != null){
            param.put("thirdOpenType", weibaoShop.getThirdOpenType());
        }
        param.put("productCode", productCode);
        param.put("merchantId", merchantId);
        param.put("shopId", shopId);
        String dataJson = param.toJSONString();
        String data = WeBaoAesUtil.encryptAes(apiKey, dataJson);
        TreeMap<String, Object> map = new TreeMap<>();
        map.put("appKey", req.getAppKey());
        map.put("timestamp", req.getTimestamp());
        map.put("data", data);
        String paramsString = SignUtil.getParamsString(map);
        String sign = SignUtil.sign(paramsString, appSecret);
        req.setSign(sign);
        req.setData(data);

        log.info("url : {}", host + DETAIL_URL);
        log.info("body : {}", dataJson);
        log.info("body : {}", req);
        String resp = HttpUtil.post(host + DETAIL_URL, req.toString());
        log.info("resp : {}", resp);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            requestLogService.saveWeiBao(host + DETAIL_URL, req.toString(), resp, false);
            log.error("调用微保查询药品详情接口失败，{}", resp);
            throw new Exception("调用微保查询药品详情接口失败");
        }
        JSONObject response = JSON.parseObject(resp);
        if (response.getIntValue("code") != 200) {
            requestLogService.saveWeiBao(host + DETAIL_URL, req.toString(), resp, false);
            log.error("调用微保查询药品详情接口失败，{}", resp);
            throw new Exception("调用微保查询药品详情接口失败");
        }
        requestLogService.saveWeiBao(host + DETAIL_URL, req.toString(), resp, true);
        log.info("调用微保查询药品详情接口成功，{}", resp);

        JSONObject responseData = response.getJSONObject("data");
        WeiBaoDetailJDRespDTO weiBaoDetailResp = JSONObject.parseObject(responseData.toJSONString(), WeiBaoDetailJDRespDTO.class);
        return weiBaoDetailResp;
    }

    /**
     * 商品详情
     */
    public CodexWeibao detail(String productCode,
                              Long merchantId,
                              Long shopId,
                              String source) throws Exception {
        WeiBaoBaseDTO req = new WeiBaoBaseDTO(appKey);

        JSONObject param = new JSONObject();
        WeibaoShop weibaoShop = weibaoShopService.getByShopId(merchantId,shopId);
        if(weibaoShop != null){
            param.put("thirdOpenType", weibaoShop.getThirdOpenType());
        }
        param.put("productCode", productCode);
        param.put("merchantId", merchantId);
        param.put("shopId", shopId);
        String dataJson = param.toJSONString();
        String data = WeBaoAesUtil.encryptAes(apiKey, dataJson);
        TreeMap<String, Object> map = new TreeMap<>();
        map.put("appKey", req.getAppKey());
        map.put("timestamp", req.getTimestamp());
        map.put("data", data);
        String paramsString = SignUtil.getParamsString(map);
        String sign = SignUtil.sign(paramsString, appSecret);
        req.setSign(sign);
        req.setData(data);

        log.info("url : {}", host + DETAIL_URL);
        log.info("body : {}", dataJson);
        log.info("body : {}", req);
        String resp = HttpUtil.post(host + DETAIL_URL, req.toString());
        log.info("resp : {}", resp);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            requestLogService.saveWeiBao(host + DETAIL_URL, req.toString(), resp, false);
            log.error("调用微保查询药品详情接口失败，{}", resp);
            throw new Exception("调用微保查询药品详情接口失败");
        }
        JSONObject response = JSON.parseObject(resp);
        if (response.getIntValue("code") != 200) {
            requestLogService.saveWeiBao(host + DETAIL_URL, req.toString(), resp, false);
            log.error("调用微保查询药品详情接口失败，{}", resp);
            throw new Exception("调用微保查询药品详情接口失败");
        }
        requestLogService.saveWeiBao(host + DETAIL_URL, req.toString(), resp, true);
        log.info("调用微保查询药品详情接口成功，{}", resp);

        JSONObject responseData = response.getJSONObject("data");
        WeiBaoDetailRespDTO weiBaoDetailResp = JSONObject.parseObject(responseData.toJSONString(), WeiBaoDetailRespDTO.class);
        CodexWeibaoTemp temp = codexWeibaoTempService.getByProductCode(productCode);
        temp.fill(weiBaoDetailResp);
        if(weiBaoDetailResp.getThirdOpenType() != null && weiBaoDetailResp.getThirdOpenType() == 1){
            temp.setProductCode(productCode);
            temp.setShopId(shopId);
        }
        codexWeibaoTempService.updateById(temp);

        CodexWeibao codexWeibao = new CodexWeibao(temp);

        return codexBaseService.saveWeiBao(codexWeibao, source);
    }

    /**
     * 库存查询
     */
    public WeiBaoStockRespDTO stock(String productCode,
                                    Long merchantId,
                                    Long shopId) throws Exception {
        WeiBaoBaseDTO req = new WeiBaoBaseDTO(appKey);

        JSONObject param = new JSONObject();
        WeibaoShop weibaoShop = weibaoShopService.getByShopId(merchantId,shopId);
        if(weibaoShop != null){
            param.put("thirdOpenType", weibaoShop.getThirdOpenType());
        }
        param.put("productCode", productCode);
        param.put("shopId", shopId);
        param.put("merchantId", merchantId);
        String dataJson = param.toJSONString();
        String data = WeBaoAesUtil.encryptAes(apiKey, dataJson);
        TreeMap<String, Object> map = new TreeMap<>();
        map.put("appKey", req.getAppKey());
        map.put("timestamp", req.getTimestamp());
        map.put("data", data);
        String paramsString = SignUtil.getParamsString(map);
        String sign = SignUtil.sign(paramsString, appSecret);
        req.setSign(sign);
        req.setData(data);

        log.info("url : {}", host + STOCK_URL);
        log.info("body : {}", dataJson);
        log.info("body : {}", req);
        String resp = HttpUtil.post(host + STOCK_URL, req.toString());
        log.info("resp : {}", resp);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            requestLogService.saveWeiBao(host + STOCK_URL, req.toString(), resp, false);
            log.error("调用微保查库存接口失败，{}", resp);
            throw new Exception("调用微保查库存接口失败");
        }
        JSONObject response = JSON.parseObject(resp);
        if (response.getIntValue("code") != 200) {
            requestLogService.saveWeiBao(host + STOCK_URL, req.toString(), resp, false);
            log.error("调用微保查库存接口失败，{}", resp);
            throw new Exception("调用微保查库存接口失败");
        }
        requestLogService.saveWeiBao(host + STOCK_URL, req.toString(), resp, true);
        log.info("调用微保查库存接口成功，{}", resp);

        JSONObject responseData = response.getJSONObject("data");
        return JSONObject.parseObject(responseData.toJSONString(), WeiBaoStockRespDTO.class);
    }


    public WeiBaoCreateOrderRespDTO preCreateOrder(WeiBaoCreateOrderDTO dto) throws Exception {
        List<MerchantDTO> merchantOrders = dto.getMerchantOrders();
        for(MerchantDTO merchantDTO : merchantOrders){
            WeibaoShop weibaoShop = weibaoShopService.getByShopId(merchantDTO.getMerchantId(),merchantDTO.getShopId());
            if(weibaoShop != null){
                merchantDTO.setThirdOpenType(weibaoShop.getThirdOpenType());
            }
        }
        dto.setMerchantOrders(merchantOrders);
        BaiduApiUtil.Address address = BaiduApiUtil.convert(dto.getDeliveryAddress().getLongitude(), dto.getDeliveryAddress().getLatitude());
        dto.getDeliveryAddress().setLongitude(address.x);
        dto.getDeliveryAddress().setLatitude(address.y);

        WeiBaoBaseDTO req = new WeiBaoBaseDTO(appKey);

        String dataJson = dto.toJsonStr();
        String data = WeBaoAesUtil.encryptAes(apiKey, dataJson);
        TreeMap<String, Object> map = new TreeMap<>();
        map.put("appKey", req.getAppKey());
        map.put("timestamp", req.getTimestamp());
        map.put("data", data);
        String paramsString = SignUtil.getParamsString(map);
        String sign = SignUtil.sign(paramsString, appSecret);
        req.setSign(sign);
        req.setData(data);

        log.info("url : {}", host + CREATE_ORDER_URL);
        log.info("body : {}", dataJson);
        log.info("body : {}", req);
        String resp = HttpUtil.post(host + CREATE_ORDER_URL, req.toString());
        log.info("resp : {}", resp);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            requestLogService.saveWeiBao(host + CREATE_ORDER_URL, req.toString(), resp, false);
            log.error("调用微保预下单接口失败，{}", resp);
            throw new Exception("调用微保预下单接口失败");
        }
        JSONObject response = JSON.parseObject(resp);
        if (response.getIntValue("code") != 200) {
            requestLogService.saveWeiBao(host + CREATE_ORDER_URL, req.toString(), resp, false);
            log.error("调用微保预下单接口失败，{}", resp);
            throw new Exception("调用微保预下单接口失败");
        }
        requestLogService.saveWeiBao(host + CREATE_ORDER_URL, req.toString(), resp, true);
        log.info("调用微保预下单接口成功，{}", resp);

        JSONObject responseData = response.getJSONObject("data");
        return JSONObject.parseObject(responseData.toJSONString(), WeiBaoCreateOrderRespDTO.class);
    }

    public static void main(String[] args) throws Exception {
        // 总页数（从1到21）
        Integer totalPages = 21;
        // 用于存储所有页的最终结果
        List<CodexWeibaoTemp> finalResult = new ArrayList<>();
        // 循环从1到21页
        for (int page = 1; page <= totalPages; page++) {
            try {
                WeiBaoBaseDTO req = new WeiBaoBaseDTO("3e0f3646737249408072200f57e44d33");
                JSONObject param = new JSONObject();
                param.put("thirdOpenType", null);
                param.put("keyword", "原研药");
                param.put("merchantId", 8);
                param.put("shopId", 205878);
                param.put("page", page);
                param.put("pageSize", 20);
                String dataJson = param.toJSONString();
                String data = WeBaoAesUtil.encryptAes("6B32653A28DC7440E44245588A784D95", dataJson);
                // 4. 构建签名参数
                TreeMap<String, Object> map = new TreeMap<>();
                map.put("appKey", req.getAppKey());
                map.put("timestamp", req.getTimestamp());
                map.put("data", data);
                String paramsString = SignUtil.getParamsString(map);
                String sign = SignUtil.sign(paramsString, "LuB86GDpg+AdUdyIEPNVmfum2hqC6Hlb4PjcNM2embQ=");
                req.setSign(sign);
                req.setData(data);
                // 6. 发送POST请求
                String resp = HttpUtil.post("https://api.weibaokangjian.com/open" + "/product/search/v1", req.toString());
                JSONObject response = JSON.parseObject(resp);
                JSONObject responseData = response.getJSONObject("data");
                String listStr = responseData.getString("list");

                // 8. 处理空数据情况
                if (StringUtils.isBlank(listStr) || "null".equals(listStr)) {
                    log.info("第{}页调用微保搜药接口成功，没有查到药品", page);
                    continue; // 跳过当前页，继续下一页
                }
                JSONArray array = responseData.getJSONArray("list");
                List<WeiBaoSearchRespDTO> currentPageList = JSONArray.parseArray(array.toJSONString(), WeiBaoSearchRespDTO.class);
                List<CodexWeibaoTemp> currentPageResult = currentPageList.stream()
                        .map(CodexWeibaoTemp::new)
                        .collect(Collectors.toList());
                finalResult.addAll(currentPageResult);
                log.info("第{}页查询完成，获取到{}条数据", page, currentPageResult.size());
                Thread.sleep(100);
            } catch (Exception e) {
                log.error("第{}页查询失败：{}", page, e.getMessage(), e);
            }
        }
        // 输出所有页的汇总结果
        System.out.printf("最终汇总结果（共%s条）：%s\n", finalResult.size(), JSON.toJSONString(finalResult));
        generateExcel(finalResult, "微保原研药数据_" + new Date().getTime() + ".xlsx");
    }


    /**
     * 将药品数据生成Excel文件并保存到本地
     * @param dataList 药品数据列表
     * @param filePath 保存路径（包含文件名）
     */
    public static void generateExcel(List<CodexWeibaoTemp> dataList, String filePath) {
        // 1. 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        // 2. 创建工作表
        Sheet sheet = workbook.createSheet("微保原研药数据");

        // 3. 创建表头行
        Row headerRow = sheet.createRow(0);
        // 定义表头字段
        String[] headers = {
                "微保ID", "产品编码", "药品名称", "通用名", "品牌名", "批准文号",
                "OTC标识", "是否需要处方", "头图", "国标码", "规格", "厂家",
                "价格", "商户ID", "库存", "门店ID"
        };

        // 4. 设置表头样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true); // 加粗
        headerStyle.setFont(font);
        headerStyle.setAlignment(HorizontalAlignment.CENTER); // 居中

        // 5. 填充表头
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            // 自动调整列宽
            sheet.autoSizeColumn(i);
        }

        // 6. 填充数据行
        for (int rowNum = 0; rowNum < dataList.size(); rowNum++) {
            CodexWeibaoTemp item = dataList.get(rowNum);
            Row dataRow = sheet.createRow(rowNum + 1);

            // 按顺序填充单元格数据
            dataRow.createCell(0).setCellValue(item.getWeibaoId() != null ? item.getWeibaoId() : 0);
            dataRow.createCell(1).setCellValue(item.getProductCode() != null ? item.getProductCode() : "");
            dataRow.createCell(2).setCellValue(item.getName() != null ? item.getName() : "");
            dataRow.createCell(3).setCellValue(item.getCommonName() != null ? item.getCommonName() : "");
            dataRow.createCell(4).setCellValue(item.getBrandName() != null ? item.getBrandName() : "");
            dataRow.createCell(5).setCellValue(item.getApproveNumber() != null ? item.getApproveNumber() : "");
            dataRow.createCell(6).setCellValue(item.getOtcMark() != null ? item.getOtcMark() : 0);
            dataRow.createCell(7).setCellValue(item.getOtcCanBuyFlag() != null ? item.getOtcCanBuyFlag() : 0);
            dataRow.createCell(8).setCellValue(item.getListIcon() != null ? item.getListIcon() : "");
            dataRow.createCell(9).setCellValue(item.getCountryCode() != null ? item.getCountryCode() : "");
            dataRow.createCell(10).setCellValue(item.getSpecs() != null ? item.getSpecs() : "");
            dataRow.createCell(11).setCellValue(item.getFactory() != null ? item.getFactory() : "");
            dataRow.createCell(12).setCellValue(item.getShowPrice() != null ? item.getShowPrice().doubleValue() : 0.0);
            dataRow.createCell(13).setCellValue(item.getMerchantId() != null ? item.getMerchantId() : 0);
            dataRow.createCell(14).setCellValue(item.getStock() != null ? item.getStock().doubleValue() : 0.0);
            dataRow.createCell(15).setCellValue(item.getShopId() != null ? item.getShopId() : 0);
        }

        // 7. 写入文件到本地
        try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
            workbook.write(outputStream);
            workbook.close();
            System.out.println("Excel文件生成成功，路径：" + System.getProperty("user.dir") + "/" + filePath);
        } catch (Exception e) {
            log.error("生成Excel文件失败", e);
            throw new RuntimeException("生成Excel文件失败", e);
        }
    }


    /**
     * 下单
     */
    public WeiBaoConfirmRespDTO confirm(String orderNo) throws Exception {
        WeiBaoBaseDTO req = new WeiBaoBaseDTO(appKey);
        JSONObject param = new JSONObject();
        WeibaoOrder weibaoOrder = weibaoOrderService.getByOrderNo(orderNo);
        if(WeibaoOrder.TYPE_PRESCRIPTION == weibaoOrder.getType()){
            HuameiOrder order = huameiOrderMapper.selectById(weibaoOrder.getHuameiOrderId());
            Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
            PersonAddress personAddress;
            QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            if (quoteinterrogation.getAddressId() != null) {
                personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
            } else {
                personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
            }
            List<WesternPrescriptionItem>  westernPrescriptionItems = westernPrescriptionItemService.list(new LambdaQueryWrapper<WesternPrescriptionItem>().eq(WesternPrescriptionItem::getPrescriptionId, order.getPrescriptionId()));
            WesternPrescriptionItem westernPrescriptionItemVO = westernPrescriptionItems.get(0);
            CodexWeibao codexWeibao = codexWeibaoMapper.selectOne(new LambdaQueryWrapper<CodexWeibao>().eq(CodexWeibao::getBaseId, westernPrescriptionItemVO.getCodexId()));
            WeibaoShop weibaoShop = weibaoShopService.getOne(new LambdaQueryWrapper<WeibaoShop>().eq(WeibaoShop::getShopId, codexWeibao.getShopId()));
            param.put("thirdOpenType", weibaoShop.getThirdOpenType());
            DeliveryAddressDTO deliveryAddressDTO = new DeliveryAddressDTO(personAddress);
            param.put("deliveryAddress", deliveryAddressDTO);
        } else {
            OrderAddress orderAddress = orderAddressService.getByOrderId(weibaoOrder.getHuameiOrderId().intValue());
            List<OrderGoods> goodsList = orderGoodsService.listByOrderId(weibaoOrder.getHuameiOrderId().intValue());
            CodexWeibao codexWeibao = codexWeibaoMapper.selectOne(new LambdaQueryWrapper<CodexWeibao>().eq(CodexWeibao::getBaseId, goodsList.get(0).getBizId()));
            WeibaoShop weibaoShop = weibaoShopService.getOne(new LambdaQueryWrapper<WeibaoShop>().eq(WeibaoShop::getShopId, codexWeibao.getShopId()));
            if(weibaoShop != null){
                param.put("thirdOpenType", weibaoShop.getThirdOpenType());
                DeliveryAddressDTO deliveryAddressDTO = new DeliveryAddressDTO(orderAddress);
                param.put("deliveryAddress", deliveryAddressDTO);
            }
        }
        param.put("orderNo", orderNo);
        String dataJson = param.toJSONString();
        String data = WeBaoAesUtil.encryptAes(apiKey, dataJson);
        TreeMap<String, Object> map = new TreeMap<>();
        map.put("appKey", req.getAppKey());
        map.put("timestamp", req.getTimestamp());
        map.put("data", data);
        String paramsString = SignUtil.getParamsString(map);
        String sign = SignUtil.sign(paramsString, appSecret);
        req.setSign(sign);
        req.setData(data);

        log.info("url : {}", host + CONFIRM_ORDER_URL);
        log.info("body : {}", dataJson);
        log.info("body : {}", req);
        String resp = HttpUtil.post(host + CONFIRM_ORDER_URL, req.toString());
        log.info("resp : {}", resp);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            requestLogService.saveWeiBao(host + CONFIRM_ORDER_URL, req.toString(), resp, false);
            log.error("调用微保下单接口失败，{}", resp);
            throw new Exception("调用微保下单接口失败");
        }
        JSONObject response = JSON.parseObject(resp);
        // 201002  订单超时取消
        if (response.getIntValue("code") == 201002) {
            throw new TimeoutException("订单超时取消");
        }
        if (response.getIntValue("code") != 200) {
            requestLogService.saveWeiBao(host + CONFIRM_ORDER_URL, req.toString(), resp, false);
            log.error("调用微保下单接口失败，{}", resp);
            throw new Exception("调用微保下单接口失败");
        }
        requestLogService.saveWeiBao(host + CONFIRM_ORDER_URL, req.toString(), resp, true);
        log.info("调用微保下单接口成功，{}", resp);

        JSONObject responseData = response.getJSONObject("data");
        return JSONObject.parseObject(responseData.toJSONString(), WeiBaoConfirmRespDTO.class);
    }

    /**
     * 获取调起微信支付的参数
     */
    public JSONObject createWxPay(String openId,
                                  BigDecimal totalFee,
                                  String outTradeNo,
                                  String type) throws Exception {
        UnifiedOrderDTO dto = new UnifiedOrderDTO();
        dto.setAppCode("1002");
        dto.setPayCode("WX_JSAPI");
        if (totalFee.compareTo(BigDecimal.ZERO) == 0) {
            dto.setAmount("0");
        } else {
            dto.setAmount(totalFee.toString());
        }
        dto.setPayOrderNo(outTradeNo);
        dto.setSubject("处方支付");
        dto.setTimestamp(System.currentTimeMillis());
        dto.setNotifyUrl(domainUrl + "api/weiBao/payNotify/" + type);
        dto.setChannelUser(openId);
        dto.setSign(SignKit.getSign(dto));

        log.info("url : {}", payHost);
        log.info("body : {}", dto.toJsonStr());
        String resp = HttpUtil.post(payHost, dto.toJsonStr());
        log.info("resp : {}", resp);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            requestLogService.saveWeiBao(payHost, dto.toJsonStr(), resp, false);
            log.error("调用微保获取调起微信支付的参数接口失败，{}", resp);
            throw new Exception("调用微保获取调起微信支付的参数接口失败");
        }
        JSONObject response = JSON.parseObject(resp);
        requestLogService.saveWeiBao(payHost, dto.toJsonStr(), resp, true);
        log.info("调用微保获取调起微信支付的参数接口成功，{}", resp);

        return response.getJSONObject("payDataInfo");
    }

    /**
     * 获取调起微信支付的参数
     */
    public JSONObject createWxPayH5(BigDecimal totalFee,
                                  String outTradeNo,
                                  String type,
                                    String ip,
                                    String h5hlwyyPayHost) throws Exception {
        UnifiedOrderDTO dto = new UnifiedOrderDTO();
        dto.setClientIp(ip);
        dto.setReturnUrl(h5hlwyyPayHost);
        dto.setAppCode("1002");
        dto.setPayCode("WX_H5");
        if (totalFee.compareTo(BigDecimal.ZERO) == 0) {
            dto.setAmount("0");
        } else {
            dto.setAmount(totalFee.toString());
        }
        dto.setPayOrderNo(outTradeNo);
        dto.setSubject("处方支付");
        dto.setTimestamp(System.currentTimeMillis());
        dto.setNotifyUrl(domainUrl + "api/weiBao/payNotify/" + type);
        dto.setSign(SignKit.getSign(dto));

        log.info("url : {}", payHost);
        log.info("body : {}", dto.toJsonStr());
        String resp = HttpUtil.post(payHost, dto.toJsonStr());
        log.info("resp : {}", resp);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            requestLogService.saveWeiBao(payHost, dto.toJsonStr(), resp, false);
            log.error("调用微保获取调起微信支付的参数接口失败，{}", resp);
            throw new Exception("调用微保获取调起微信支付的参数接口失败");
        }
        JSONObject response = JSON.parseObject(resp);
        requestLogService.saveWeiBao(payHost, dto.toJsonStr(), resp, true);
        log.info("调用微保获取调起微信支付的参数接口成功，{}", resp);
        JSONObject mwebUrl = new JSONObject();
        mwebUrl.put("mwebUrl", response.getJSONObject("payDataInfo").getString("h5Url") + "&redirect_url=" + h5hlwyyPayHost);
        return mwebUrl;
    }
}
