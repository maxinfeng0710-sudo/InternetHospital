package com.zeroy.huamei.hospital.rpc.dingdang.service;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.zeroy.huamei.common.BaiduApiUtil;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.hospital.codex.service.ICodexDingDangService;
import com.zeroy.huamei.hospital.rpc.dingdang.config.DdkyOpenApiClient;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.*;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 叮当店铺相关接口服务
 */
@Service
@RequiredArgsConstructor
public class DdkyShopApiService {

    private final DdkyOpenApiClient ddkyOpenApiClient;
    private final ICodexDingDangService iCodexDingDangService;

    /**
     * 根据经纬度查询店铺
     * @param request 请求参数
     * @return 店铺查询结果
     */
    public DdkyBaseResponse<ShopLocationQueryResponse> queryShopByLocation(ShopLocationQueryRequest request) throws Exception {
        final String CMD = "ddky.thirdopen.shop.location";
        BaiduApiUtil.BaiduAddressVO baiduAddressVO= BaiduApiUtil.regeo(request.getLatitude(),request.getLongitude());
        request.setLatitude(String.valueOf(baiduAddressVO.getLat()));
        request.setLongitude(String.valueOf(baiduAddressVO.getLng()));
        String location = TencentApiUtil.addressProvince(request.getLongitude(), request.getLatitude());
        request.setCityName(location);
        // 1. 拿到原始字符串
        String responseJson = ddkyOpenApiClient.postRequest(CMD, request);

        // 2. 关键：FastJSON 1.x 正确写法
        return com.alibaba.fastjson.JSON.parseObject(
                responseJson,
                new com.alibaba.fastjson.TypeReference<DdkyBaseResponse<ShopLocationQueryResponse>>() {}
        );
    }

    /**
     * 根据店铺id查询店铺接口
     * @param shopId 请求参数
     * @return 店铺查询结果
     */
    public DdkyBaseResponse<ShopByidResponse> queryShopByLocationbyid(Long shopId) throws Exception {
        final String CMD = "ddky.thirdopen.shop.byid";
        ShopByidQueryRequest request = new ShopByidQueryRequest();
        request.setShopId(shopId);
        // 1. 拿到原始字符串
        String responseJson = ddkyOpenApiClient.postRequest(CMD, request);

        // 2. 关键：FastJSON 1.x 正确写法
        return com.alibaba.fastjson.JSON.parseObject(
                responseJson,
                new com.alibaba.fastjson.TypeReference<DdkyBaseResponse<ShopByidResponse>>() {}
        );
    }

    /**
     * 查询店铺商品信息接口
     * @param request 请求参数
     * @return 店铺查询结果
     */
    public DdkyBaseResponse<ShopBaseProductListQueryResponse> queryShopByProductList(ShopProductListQueryRequest request,Integer menuid) {
        final String CMD = "ddky.thirdopen.product.list";
        // 1. 拿到原始字符串
        String responseJson = ddkyOpenApiClient.postRequest(CMD, request);

        DdkyBaseResponse<ShopProductListQueryResponse> shop =com.alibaba.fastjson.JSON.parseObject(
                responseJson,
                new com.alibaba.fastjson.TypeReference<DdkyBaseResponse<ShopProductListQueryResponse>>() {});

        ShopProductListQueryResponse data = shop.getData();
        if (shop.isSuccess()) {
            // 2. 获取商品列表
            List<ShopProductListQueryResponse.ProductInfo> rows = data.getRows();
            if(CollectionUtils.isEmpty(data.getRows())){
                return new DdkyBaseResponse<ShopBaseProductListQueryResponse>();
            }
            String skuIdStr = rows.stream()
                    .filter(product -> product != null && product.getSkuId() != null) // 过滤空商品和空skuId
                    .map(ShopProductListQueryResponse.ProductInfo::getSkuId) // 提取skuId
                    .map(String::valueOf) // 转为字符串（如果skuId是Long类型）
                    .collect(Collectors.joining(",")); // 用逗号拼接
            final String CMDPRODUCT = "ddky.thirdopen.base.product";
            request.setSkuId(skuIdStr);
            request.setName(null);
            request.setPageNo(1);
            String product = ddkyOpenApiClient.postRequest(CMDPRODUCT, request);
            DdkyBaseResponse<ShopBaseProductListQueryResponse> productshop =com.alibaba.fastjson.JSON.parseObject(
                    product,
                    new com.alibaba.fastjson.TypeReference<DdkyBaseResponse<ShopBaseProductListQueryResponse>>() {});
            ShopBaseProductListQueryResponse shopData = productshop.getData();
            if (shop.isSuccess()) {
                List<ShopBaseProductListQueryResponse.ProductInfo> productInfos = shopData.getRows();
                iCodexDingDangService.importPharmaceuticals(productInfos,menuid,rows,request.getShopId());
            }
            shopData.setPageNo(data.getPageNo());
            shopData.setPageSize(data.getPageSize());
            shopData.setTotal(data.getTotal());
            productshop.setData(shopData);
            return productshop;
        }
        return new DdkyBaseResponse<ShopBaseProductListQueryResponse>();
    }


    public ShopProductListQueryResponse.ProductInfo calcDingDangPriceSkuIdrealTime(ShopProductListQueryRequest request) {
        final String CMD = "ddky.thirdopen.product.list";
        // 1. 拿到原始字符串
        String responseJson = ddkyOpenApiClient.postRequest(CMD, request);

        DdkyBaseResponse<ShopProductListQueryResponse> shop =com.alibaba.fastjson.JSON.parseObject(
                responseJson,
                new com.alibaba.fastjson.TypeReference<DdkyBaseResponse<ShopProductListQueryResponse>>() {});

        ShopProductListQueryResponse data = shop.getData();
        if (shop.isSuccess()) {
            // 2. 获取商品列表
            List<ShopProductListQueryResponse.ProductInfo> rows = data.getRows();
            if(rows == null || rows.size() ==0){
                return null;
            }
            return rows.get(0);
        }
        return null;
    }


    /**
     * 运费查询接口
     * @param request 请求参数
     * @return 店铺查询结果
     */
    public DdkyBaseResponse<ShopProductDeliverQueryResponse> queryProductDeliver(ShopProductDeliverQueryRequest request) {
        final String CMD = "ddky.thirdopen.product.deliver";
        // 1. 拿到原始字符串
        String responseJson = ddkyOpenApiClient.postRequest(CMD, request);

        // 2. 关键：FastJSON 1.x 正确写法
        return com.alibaba.fastjson.JSON.parseObject(
                responseJson,
                new com.alibaba.fastjson.TypeReference<DdkyBaseResponse<ShopProductDeliverQueryResponse>>() {}
        );
    }

    /**
     * 订单推送接口
     * @param request 订单推送请求参数
     * @return 推送结果，data为叮当生成的订单号
     */
    public DdkyBaseResponse<Long> pushOrder(OrderPushRequest request) {
        final String CMD = "ddky.thirdopen.order.push";
        // 1. 拿到原始字符串
        String responseJson = ddkyOpenApiClient.postRequest(CMD, request);

        // 2. 关键：FastJSON 1.x 正确写法
        return com.alibaba.fastjson.JSON.parseObject(
                responseJson,
                new com.alibaba.fastjson.TypeReference<DdkyBaseResponse<Long>>() {}
        );
    }

    /**
     * 订单取消接口
     * @param request 订单取消接口
     * @return 推送结果，data为叮当生成的订单号
     */
    public DdkyBaseResponse<String> orderCancel(OrderCancelRequest request) {
        final String CMD = "ddky.thirdopen.order.cancel";
        // 1. 拿到原始字符串
        String responseJson = ddkyOpenApiClient.postRequest(CMD, request);

        // 2. 关键：FastJSON 1.x 正确写法
        return com.alibaba.fastjson.JSON.parseObject(
                responseJson,
                new com.alibaba.fastjson.TypeReference<DdkyBaseResponse<String>>() {}
        );
    }

    /**
     * 订单支付接口
     * @param request 订单支付接口
     * @return 推送结果，data为叮当生成的订单号
     */
    public DdkyBaseResponse<String> payUrl(PayUrlRequest request) {
        final String CMD = "ddky.thirdopen.order.pay.url";
        // 1. 拿到原始字符串
        String responseJson = ddkyOpenApiClient.postRequest(CMD, request);

        // 2. 关键：FastJSON 1.x 正确写法
        return com.alibaba.fastjson.JSON.parseObject(
                responseJson,
                new com.alibaba.fastjson.TypeReference<DdkyBaseResponse<String>>() {}
        );
    }

}
