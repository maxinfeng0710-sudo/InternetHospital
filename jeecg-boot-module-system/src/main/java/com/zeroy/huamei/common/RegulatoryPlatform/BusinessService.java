package com.zeroy.huamei.common.RegulatoryPlatform;

import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BusinessService {

    // 注入工具类
    @Autowired
    private RegulatoryPlatformClient regulatoryClient;

    public void doSomething() {
        try {
            // 构建请求体（数组格式，符合接口规范）
            String requestBody = "[{\"id\":1,\"name\":\"测试数据\"}]";

            // 调用监管平台接口
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "openOrganSubject",               // 方法名
                    requestBody                       // 请求体
            );

            System.out.println("接口响应: " + response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
