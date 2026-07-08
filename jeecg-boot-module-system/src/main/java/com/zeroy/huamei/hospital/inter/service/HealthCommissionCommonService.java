package com.zeroy.huamei.hospital.inter.service;

import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.ngari.common.mode.HisResponseTO;
import com.zeroy.huamei.hospital.hcInterface.entity.ZeroyHcInterface;
import com.zeroy.huamei.hospital.hcInterface.service.IZeroyHcInterfaceService;
import lombok.extern.slf4j.Slf4j;
import ngari.openapi.util.FileAuth;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLContext;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 卫健委接口 - 通用处理类
 * @Author: zeroy-cloud
 * @Date: 2022-07-04
 * @Version: V1.0
 */
@Service
@DS("hmService")
@Slf4j
public class HealthCommissionCommonService {

    @Value("${backFilePath}")
    String backFilePath;

    @Value("${hcFileUploadUrl}")//卫健委文件上传接口url
    String hcFileUploadUrl;


    @Value("${hcUnitID}")
    String hcUnitID;
    @Value("${hcOrganID}")
    String hcOrganID;
    @Value("${hcOrganName}")
    String hcOrganName;


    @Value("${hcAppKey}")
    String hcAppKey;
    @Value("${hcAppSecret}")
    String hcAppSecret;

    public String getHcOrganName() {
        return hcOrganName;
    }

    public String getHcOrganID() {
        return hcOrganID;
    }

    public String getHcUnitID() {
        return hcUnitID;
    }



    @Autowired
    private IZeroyHcInterfaceService zeroyHcInterfaceService;

    public boolean reqInterface(String serviceId, String method, JSONObject params) {
        String uuid = UUID.randomUUID().toString();
        long currentTimeLong = System.currentTimeMillis();
        log.info("reqInterface: " + uuid + "/" + serviceId + "/" + method + "/" + params.toJSONString());
        ZeroyHcInterface entity = new ZeroyHcInterface();
        entity.setId(uuid);
        entity.setCreateTime(new Date());
        entity.setReqContent(params.toJSONString());

        //String signStr="requestBody=LTG+UD3Bc5Elh3TV3CWHtSK&secret=123&X-Ca-Appkey=1&X-Ca-Encryption=AES&X-Ca-Nonce="+uuid+"&X-Ca-Timestamp="+currentTimeLong+"&X-Service-Id="+serviceId+"&X-Service-Method="+method;

        zeroyHcInterfaceService.save(entity);
        log.info("reqInterface: " + uuid + "/" + serviceId + "/" + method + "/" + params.toJSONString());
        return false;
    }


    public boolean reqInterface(String serviceId, String method, JSONObject reqs, HisResponseTO res) {
        String uuid = UUID.randomUUID().toString();

        String req = reqs.toJSONString();
        JSONObject params = new JSONObject();
        params.put("code", res.getMsgCode());
        params.put("msg", res.getMsg());
        params.put("boday", res.getBody());

        log.info("reqInterface: " + uuid + "/" + serviceId + "/" + method + "/" + req);
        log.info("reqInterface: " + uuid + "/" + serviceId + "/" + method + "/" + params.toJSONString());
        ZeroyHcInterface entity = new ZeroyHcInterface();
        entity.setId(uuid);
        entity.setService(serviceId);
        entity.setMethod(method);
        entity.setCreateTime(new Date());
        entity.setReqContent(req);
        entity.setResContent(params.toJSONString());
        entity.setReqSuccess("200".equals(res.getMsgCode()) ? 1 : 0);
        zeroyHcInterfaceService.save(entity);
        if (!"200".equals(res.getMsgCode())) {
            return false;
        }
        return true;
    }

    public boolean reqInterface(String serviceId, String method, String req, HisResponseTO res) {
        String uuid = UUID.randomUUID().toString();

        JSONObject params = new JSONObject();
        params.put("code", res.getMsgCode());
        params.put("msg", res.getMsg());
        params.put("boday", res.getBody());

        log.info("reqInterface: " + uuid + "/" + serviceId + "/" + method + "/" + req);
        log.info("reqInterface: " + uuid + "/" + serviceId + "/" + method + "/" + params.toJSONString());
        ZeroyHcInterface entity = new ZeroyHcInterface();
        entity.setId(uuid);
        entity.setService(serviceId);
        entity.setMethod(method);
        entity.setCreateTime(new Date());
        entity.setReqContent(req);
        entity.setResContent(params.toJSONString());
        entity.setReqSuccess("200".equals(res.getMsgCode()) ? 1 : 0);
        zeroyHcInterfaceService.save(entity);
        if (!"200".equals(res.getMsgCode())) {
            return false;
        }
        return true;
    }

    public boolean reqInterfaceNew(String serviceId, String method, String req, String res) {
        String uuid = UUID.randomUUID().toString();

        log.info("reqInterface: " + uuid + "/" + serviceId + "/" + method + "/" + req);
        log.info("reqInterface: " + uuid + "/" + serviceId + "/" + method + "/" + res);

        ZeroyHcInterface entity = new ZeroyHcInterface();
        entity.setId(uuid);
        entity.setService(serviceId);
        entity.setMethod(method);
        entity.setCreateTime(new Date());
        entity.setReqContent(req);
        entity.setResContent(res);
        // 解析响应中的业务状态码（默认错误码500）
        String msgCode = "500";
        boolean isSuccess = false;

        try {
            // 1. 清理伪JSON格式：去除首尾大括号，分割键值对
            String cleanRes = res.trim().replaceAll("^\\{|\\}$", "");
            if (cleanRes.isEmpty()) {
                log.warn("响应内容为空，响应原始值: {}", res);
                throw new IllegalArgumentException("响应内容为空，无法解析");
            }

            // 2. 分割键值对（处理值中可能包含的逗号，优先按“键=值,”分割）
            String[] keyValuePairs = cleanRes.split(",(?=\\s*[a-zA-Z0-9_]+=)");
            for (String pair : keyValuePairs) {
                pair = pair.trim();
                if (pair.isEmpty()) continue;

                // 3. 分割键和值（按第一个“=”分割，避免值中包含“=”）
                int eqIndex = pair.indexOf('=');
                if (eqIndex == -1) {
                    log.warn("无效的键值对格式，跳过该对: {}", pair);
                    continue;
                }

                String key = pair.substring(0, eqIndex).trim();
                String value = pair.substring(eqIndex + 1).trim();

                // 4. 提取目标字段（msgCode和success）
                if ("msgCode".equals(key)) {
                    msgCode = value; // 直接获取msgCode值（如200、-2）
                } else if ("success".equals(key)) {
                    isSuccess = "true".equalsIgnoreCase(value); // 解析布尔值
                } else if ("msg".equals(key)) {
                    // 可选：如需保存msg信息，可在此处赋值给entity
                    // entity.setResMsg(value);
                }
            }

            // 5. 校验msgCode是否成功提取
            if ("500".equals(msgCode) && !res.contains("msgCode=500")) {
                log.warn("未从响应中解析到msgCode，响应内容: {}", res);
                msgCode = "UNKNOWN";
            }

        } catch (Exception e) {
            log.error("解析伪JSON响应失败，响应内容: {}", res, e);
            // 解析失败时标记为请求失败
            entity.setReqSuccess(0);
            zeroyHcInterfaceService.save(entity);
            return false;
        }

        // 设置请求成功状态（1：成功，0：失败）
        entity.setReqSuccess("200".equals(msgCode) ? 1 : 0);
        zeroyHcInterfaceService.save(entity);

        // 签名不合法或非200状态码时返回false
        if ("40010".equals(msgCode) || !"200".equals(msgCode)) {
            return false;
        }
        return true;
    }

    /**
     * 卫健委上传文件接口，正确上传时返回文件的ID
     *
     * @param file
     * @return
     */
    public String uploadFile(String file) {
        if (StringUtils.isBlank(file)) {
            return "";
        }

        FileAuth fileAuth = new FileAuth(hcAppKey, hcAppSecret);
        Map<String, Object> res = uploadFileByHTTP(fileAuth, file);
        log.info("hc upload file:" + res);
        if (null != res.get("statusCode") && Integer.parseInt(res.get("statusCode") + "") == 200) {
            JSONObject data = JSONObject.parseObject(res.get("data") + "");
            if (data.getBooleanValue("success")) {
                return data.getJSONObject("record").getString("fileId");
            }
        }
        return "";
    }


    public String uploadFileNew(String file,String uploadUrl) {
        if (StringUtils.isBlank(file)) {
            return "";
        }

        FileAuth fileAuth = new FileAuth(hcAppKey, hcAppSecret);
        Map<String, Object> res = uploadFileByHTTPNew(fileAuth, file, uploadUrl);
        log.info("hc upload file:" + res);
        if (null != res.get("statusCode") && Integer.parseInt(res.get("statusCode") + "") == 200) {
            JSONObject data = JSONObject.parseObject(res.get("data") + "");
            if (data.getBooleanValue("success")) {
                return data.getJSONObject("record").getString("fileId");
            }
        }
        return "";
    }

//    private Map<String, Object> uploadFileByHTTP(FileAuth fileAuth, String filePath) {
//        String uptk = fileAuth.createUploadToken("other-doc");
//        File postFile = new File(filePath);
//        Map<String, Object> resultMap = new HashMap<>();
//        try {
//            // 👇 创建跳过 SSL 验证的 HttpClient
//            SSLContext sslContext = SSLContexts.custom()
//                    .loadTrustMaterial(null, (chain, authType) -> true) // 信任所有证书
//                    .build();
//            SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(
//                    sslContext,
//                    NoopHostnameVerifier.INSTANCE // 跳过主机名校验
//            );
//            Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory>create()
//                    .register("http", PlainConnectionSocketFactory.getSocketFactory())
//                    .register("https", sslSocketFactory)
//                    .build();
//            PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(socketFactoryRegistry);
//
//            CloseableHttpClient httpClient = HttpClients.custom()
//                    .setSSLSocketFactory(sslSocketFactory)
//                    .setConnectionManager(connectionManager)
//                    .build();
//            HttpPost httpPost = new HttpPost(hcFileUploadUrl);
//            httpPost.addHeader("X-Authorization", uptk);
//            FileBody fundFileBin = new FileBody(postFile);
//            MultipartEntityBuilder multipartEntity = MultipartEntityBuilder.create();
//            multipartEntity.addPart("chunk", fundFileBin);
//            HttpEntity reqEntity = multipartEntity.build();
//            httpPost.setEntity(reqEntity);
//            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
//                resultMap.put("statusCode", response.getStatusLine().getStatusCode());
//                HttpEntity resEntity = response.getEntity();
//                if (resEntity != null) {
//                    resultMap.put("data", EntityUtils.toString(resEntity, StandardCharsets.UTF_8));
//                    EntityUtils.consume(resEntity);
//                }
//            }
//            httpClient.close();
//        } catch (Exception e) {
//            e.printStackTrace();
//            log.error(e.getMessage());
//        }
//        return resultMap;
//    }


    private Map<String, Object> uploadFileByHTTP(FileAuth fileAuth, String fileUrl) {
        String uptk = fileAuth.createUploadToken("other-doc");
        Map<String, Object> resultMap = new HashMap<>();

        try (CloseableHttpClient httpClient = createHttpClient()) {
            // 创建HTTP POST请求
            HttpPost httpPost = new HttpPost(hcFileUploadUrl);
            httpPost.addHeader("X-Authorization", uptk);

            // 从网络URL获取文件流
            URL url = new URL(fileUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            // 检查响应状态
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                resultMap.put("statusCode", responseCode);
                resultMap.put("error", "无法下载文件，HTTP状态码: " + responseCode);
                return resultMap;
            }

            // 获取文件名（从URL或Content-Disposition头中提取）
            String fileName = extractFileName(connection, fileUrl);

            // 创建基于输入流的请求体
            try (InputStream inputStream = connection.getInputStream()) {
                MultipartEntityBuilder multipartEntity = MultipartEntityBuilder.create();
                multipartEntity.addBinaryBody("chunk", inputStream, ContentType.DEFAULT_BINARY, fileName);

                HttpEntity reqEntity = multipartEntity.build();
                httpPost.setEntity(reqEntity);

                // 执行上传请求
                try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                    resultMap.put("statusCode", response.getStatusLine().getStatusCode());
                    HttpEntity resEntity = response.getEntity();
                    if (resEntity != null) {
                        resultMap.put("data", EntityUtils.toString(resEntity, StandardCharsets.UTF_8));
                        EntityUtils.consume(resEntity);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("文件上传异常: {}", e.getMessage());
            resultMap.put("error", "上传过程发生异常: " + e.getMessage());
        }

        return resultMap;
    }

    private Map<String, Object> uploadFileByHTTPNew(FileAuth fileAuth, String fileUrl,String uploadUrl) {
        String uptk = fileAuth.createUploadToken("other-doc");
        Map<String, Object> resultMap = new HashMap<>();

        try (CloseableHttpClient httpClient = createHttpClient()) {
            // 创建HTTP POST请求
            HttpPost httpPost = new HttpPost(uploadUrl);
            httpPost.addHeader("X-Authorization", uptk);

            // 从网络URL获取文件流
            URL url = new URL(fileUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            // 检查响应状态
            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                resultMap.put("statusCode", responseCode);
                resultMap.put("error", "无法下载文件，HTTP状态码: " + responseCode);
                return resultMap;
            }

            // 获取文件名（从URL或Content-Disposition头中提取）
            String fileName = extractFileName(connection, fileUrl);

            // 创建基于输入流的请求体
            try (InputStream inputStream = connection.getInputStream()) {
                MultipartEntityBuilder multipartEntity = MultipartEntityBuilder.create();
                multipartEntity.addBinaryBody("chunk", inputStream, ContentType.DEFAULT_BINARY, fileName);

                HttpEntity reqEntity = multipartEntity.build();
                httpPost.setEntity(reqEntity);

                // 执行上传请求
                try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                    resultMap.put("statusCode", response.getStatusLine().getStatusCode());
                    HttpEntity resEntity = response.getEntity();
                    if (resEntity != null) {
                        resultMap.put("data", EntityUtils.toString(resEntity, StandardCharsets.UTF_8));
                        EntityUtils.consume(resEntity);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("文件上传异常: {}", e.getMessage());
            resultMap.put("error", "上传过程发生异常: " + e.getMessage());
        }

        return resultMap;
    }

    // 提取文件名的辅助方法
    private String extractFileName(HttpURLConnection connection, String defaultName) {
        String fileName = defaultName;

        // 尝试从Content-Disposition头中提取文件名
        String contentDisposition = connection.getHeaderField("Content-Disposition");
        if (contentDisposition != null) {
            String[] parts = contentDisposition.split(";");
            for (String part : parts) {
                part = part.trim();
                if (part.startsWith("filename=")) {
                    fileName = part.substring("filename=".length()).replace("\"", "");
                    break;
                }
            }
        }

        // 如果没有从头部获取到文件名，从URL中提取
        if (fileName.equals(defaultName)) {
            int index = fileName.lastIndexOf('/');
            if (index != -1) {
                fileName = fileName.substring(index + 1);
            }
        }

        return fileName;
    }

    // 创建HTTP客户端（保留原有的SSL处理逻辑）
    private CloseableHttpClient createHttpClient() throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {
        // 创建跳过 SSL 验证的 HttpClient
        SSLContext sslContext = SSLContexts.custom()
                .loadTrustMaterial(null, (chain, authType) -> true) // 信任所有证书
                .build();
        SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(
                sslContext,
                NoopHostnameVerifier.INSTANCE // 跳过主机名校验
        );
        Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory>create()
                .register("http", PlainConnectionSocketFactory.getSocketFactory())
                .register("https", sslSocketFactory)
                .build();
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(socketFactoryRegistry);

        return HttpClients.custom()
                .setSSLSocketFactory(sslSocketFactory)
                .setConnectionManager(connectionManager)
                .build();
    }

/*    private Map<String, Object> uploadFileByHTTP(FileAuth fileAuth, String filePath) {
        String uptk = fileAuth.createUploadToken("other-doc");
        File postFile = new File(filePath);
        Map<String, Object> resultMap = new HashMap<>();
        try {
            // 👇 创建跳过 SSL 验证的 HttpClient
            SSLContext sslContext = SSLContexts.custom()
                    .loadTrustMaterial(null, (chain, authType) -> true) // 信任所有证书
                    .build();
            SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(
                    sslContext,
                    NoopHostnameVerifier.INSTANCE // 跳过主机名校验
            );
            Registry<ConnectionSocketFactory> socketFactoryRegistry = RegistryBuilder.<ConnectionSocketFactory>create()
                    .register("http", PlainConnectionSocketFactory.getSocketFactory())
                    .register("https", sslSocketFactory)
                    .build();
            PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(socketFactoryRegistry);

            CloseableHttpClient httpClient = HttpClients.custom()
                    .setSSLSocketFactory(sslSocketFactory)
                    .setConnectionManager(connectionManager)
                    .build();
            HttpPost httpPost = new HttpPost(hcFileUploadUrl);
            httpPost.addHeader("X-Authorization", uptk);
            FileBody fundFileBin = new FileBody(postFile);
            MultipartEntityBuilder multipartEntity = MultipartEntityBuilder.create();
            multipartEntity.addPart("chunk", fundFileBin);
            HttpEntity reqEntity = multipartEntity.build();
            httpPost.setEntity(reqEntity);
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                resultMap.put("statusCode", response.getStatusLine().getStatusCode());
                HttpEntity resEntity = response.getEntity();
                if (resEntity != null) {
                    resultMap.put("data", EntityUtils.toString(resEntity, StandardCharsets.UTF_8));
                    EntityUtils.consume(resEntity);
                }
            }
            httpClient.close();
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
        }
        return resultMap;
    }*/
}
