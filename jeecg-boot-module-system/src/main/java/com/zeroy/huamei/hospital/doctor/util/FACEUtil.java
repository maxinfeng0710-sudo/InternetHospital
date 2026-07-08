package com.zeroy.huamei.hospital.doctor.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class FACEUtil {

    private static final String authUrl ="https://iam.cn-north-4.myhuaweicloud.com/v3/auth/tokens";
    private static final String apiUrl = "https://face.cn-east-3.myhuaweicloud.com/v2/0ba51e06ef8010962f70c0149ddbf419/face-compare";
    private static final String username = "hmhrenlianshibie";
    private static final String password = "Hmhl1234567..";
    private static final String domainName = "hw61504599";
    private static final String projectName = "cn-east-3";

    /**
     * 判断两张人脸是否是同一个人
     * @param jsonResponse 接口返回的 JSON 响应字符串
     * @return 如果是同一个人返回 true，否则返回 false
     */
    public static boolean isSamePerson(String jsonResponse) {
        try {
            log.info("人脸识别返回：{}",jsonResponse);
            // 解析 JSON 响应
            JSONObject jsonObject = JSON.parseObject(jsonResponse);
            // 获取相似度字段
            if (jsonObject.containsKey("similarity")) {
                double similarity = jsonObject.getDoubleValue("similarity");
                // 判断相似度是否超过阈值
                return similarity > 0.93;
            } else {
                log.info("响应中未包含 similarity 字段！");
                return false;
            }
        } catch (Exception e) {
            log.info("解析 JSON 响应失败: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) throws Exception {
        // 替换为实际的项目信息和图片路径
        // 图片Base64编码（需替换为实际图片的Base64编码数据）
        String image1Base64 = convertImageUrlToBase64("https://internet-hospital.obs.cn-north-4.myhuaweicloud.com/4919022c64c12e4d4b0260961391269.png");
        String image2Base64 = convertImageUrlToBase64("https://internet-hospital.obs.cn-north-4.myhuaweicloud.com/222222.png");
        try {
            String token = getToken();
            System.out.printf("" + compareFaces(token, image1Base64, image2Base64));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String getToken() throws IOException {
        // 构造认证请求Body
        Map<String, Object> authBody = new HashMap<>();
        Map<String, Object> identity = new HashMap<>();
        Map<String, Object> passwordMap = new HashMap<>();
        Map<String, Object> user = new HashMap<>();
        user.put("name", username);
        user.put("password", password);
        Map<String, Object> domain = new HashMap<>();
        domain.put("name", domainName);
        user.put("domain", domain);
        passwordMap.put("user", user);
        identity.put("methods", new String[]{"password"});
        identity.put("password", passwordMap);
        Map<String, Object> auth = new HashMap<>();
        Map<String, Object> project = new HashMap<>();
        Map<String, Object> name = new HashMap<>();
        name.put("name", projectName);
        project.put("project", name);
        auth.put("scope", project);
        auth.put("identity", identity);
        authBody.put("auth", auth);
        ObjectMapper mapper = new ObjectMapper();
        String jsonBody = mapper.writeValueAsString(authBody);
        // 发送请求
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost post = new HttpPost(authUrl);
        post.setEntity(new StringEntity(jsonBody, "UTF-8"));
        post.setHeader("Content-Type", "application/json");
        try (CloseableHttpResponse response = httpClient.execute(post)) {
            if (response.getStatusLine().getStatusCode() == 201) {
                return response.getFirstHeader("X-Subject-Token").getValue();
            } else {
                throw new RuntimeException("获取Token失败: " + EntityUtils.toString(response.getEntity()));
            }
        }
    }

    public static String compareFaces(String token, String image1Base64, String image2Base64) throws IOException {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("image1_base64", image1Base64);
        requestBody.put("image2_base64", image2Base64);

        ObjectMapper mapper = new ObjectMapper();
        String jsonBody = mapper.writeValueAsString(requestBody);
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost post = new HttpPost(apiUrl);
        post.setEntity(new StringEntity(jsonBody, "UTF-8"));
        post.setHeader("Content-Type", "application/json");
        post.setHeader("X-Auth-Token", token);
        try (CloseableHttpResponse response = httpClient.execute(post)) {
            if (response.getStatusLine().getStatusCode() == 200) {
                return EntityUtils.toString(response.getEntity());
            } else {
                throw new RuntimeException("未上传头像无法识别，请联系管理员");
            }
        }
    }

    public static String convertImageUrlToBase64(String imageUrl) throws Exception {
        // 创建 URL 对象
        URL url = new URL(imageUrl);
        // 打开连接
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setDoInput(true);
        connection.connect();

        // 获取输入流
        try (InputStream inputStream = connection.getInputStream();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            // 读取数据到缓冲区
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            // 转换为 Base64
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        }
    }

}
