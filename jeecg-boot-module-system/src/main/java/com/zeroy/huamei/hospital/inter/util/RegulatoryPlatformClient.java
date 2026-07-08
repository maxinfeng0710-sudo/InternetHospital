package com.zeroy.huamei.hospital.inter.util;

import com.zeroy.huamei.hospital.inter.service.HealthCommissionCommonService;
import lombok.extern.slf4j.Slf4j;
import ngari.openapi.Client;
import ngari.openapi.JSONResponseBean;
import ngari.openapi.Request;
import ngari.openapi.Response;
import org.springframework.beans.factory.annotation.Autowired;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.*;
/**
 * 监管平台接口调用工具类（支持Spring注入）
 */
@Slf4j
public class RegulatoryPlatformClient {

    @Autowired
    private  HealthCommissionCommonService commonService;

    private final String appId;
    private final String appSecret;
    private final String aesEncodeKey;
    private final String apiUrl;
    private final String uploadUrl;


    // 通过构造函数注入参数（依赖注入核心）
    public RegulatoryPlatformClient(String appId, String appSecret, String aesEncodeKey, String apiUrl,String uploadUrl) {
        this.appId = appId;
        this.appSecret = appSecret;
        this.aesEncodeKey = aesEncodeKey;
        this.apiUrl = apiUrl;
        this.uploadUrl = uploadUrl;
    }

    /**
     * 发送请求到监管平台
     */
    public String sendRequest(String serviceId, String methodName, Object requestBody) throws Exception {
        // 3. 发送HTTPS POST请求
        return HttpUtil.post(apiUrl, appId, appSecret,aesEncodeKey,requestBody,serviceId,methodName);
    }


    /**
     * 正确上传时返回文件的ID
     *
     * @param file
     * @return
     */
    public String uploadFile(String file) {
        String fileId = commonService.uploadFileNew(file,uploadUrl);
        return fileId;
    }
    @Slf4j
    public static class HttpUtil {

        // 测试环境：信任所有HTTPS证书（生产环境务必删除此逻辑，替换为正规证书验证）
        private static void trustAllHosts(HttpsURLConnection connection) {
            try {
                SSLContext sslContext = SSLContext.getInstance("TLS");
                sslContext.init(null, new TrustManager[]{new X509TrustManager() {
                    @Override
                    public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                    @Override
                    public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                    @Override
                    public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                }}, new java.security.SecureRandom());
                connection.setSSLSocketFactory(sslContext.getSocketFactory());
                connection.setHostnameVerifier((hostname, session) -> true);
            } catch (Exception e) {
                throw new RuntimeException("HTTPS证书信任配置失败", e);
            }
        }

        public static String post(String apiUrl,
                                  String appId,
                                  String appSecret,
                                  String aesEncodeKey,
                                  Object param,
                                  String serviceId,
                                  String method) {
            // ===================== 打印入参 =====================

            String hisResponse= null;
            Client client = new Client(apiUrl, appId, appSecret, aesEncodeKey);
            List bodyList = new ArrayList();
            bodyList.add(param);
            Request request = new Request(serviceId, method, bodyList);
            Response response = null;
            try {
                response = client.execute(request);
            } catch (Exception e) {
                e.printStackTrace();
            }
            JSONResponseBean result = response.getJsonResponseBean();
            Object body = result.getBody();
            if (body != null) {
                hisResponse = body.toString();
            }

            return hisResponse;
        }
    }
}