package com.zeroy.huamei.hospital.rpc.dingdang.test;


import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopLocationQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.DdkyBaseResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopLocationQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.service.DdkyShopApiService;

import javax.annotation.Resource;

public class DdkyApiTest {

    @Resource
    private DdkyShopApiService ddkyShopApiService;

    public void testQueryShopByLocation() throws Exception {
        // 构建请求参数
        ShopLocationQueryRequest request = ShopLocationQueryRequest.builder()
                .longitude("116.415429")
                .latitude("39.918089")
                .cityName("北京市")
                .build();

        // 调用接口
        DdkyBaseResponse<ShopLocationQueryResponse> response = ddkyShopApiService.queryShopByLocation(request);

        // 处理结果
        if (response.isSuccess()) {
            System.out.println("查询成功，店铺信息：" + response.getData());
        } else {
            System.out.println("查询失败，错误码：" + response.getCode() + "，错误信息：" + response.getMsg());
        }
    }
}
