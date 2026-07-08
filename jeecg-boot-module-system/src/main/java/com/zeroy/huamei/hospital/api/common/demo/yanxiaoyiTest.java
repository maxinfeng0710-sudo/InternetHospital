package com.zeroy.huamei.hospital.api.common.demo;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * @author MXF
 * @date 2025/2/6
 */
public class yanxiaoyiTest {
    public static void main(String[] args) {
        String host = "https://sign-api-staging.dr-eye.net/presign-urls/sessions/6791ea7b1f97593e29bb14ff";
        String key = "Bearer 8e42347f64b189dbc0d1c305852ff4";

        try {
            // 定义接口的 URL
            URL url = new URL(host);
            // 打开连接
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            // 设置请求方法为 GET
            connection.setRequestMethod("GET");

//            添加请求头参数
            connection.setRequestProperty("Authorization", key);

            // 获取响应码
            int responseCode = connection.getResponseCode();
            System.out.println("Response Code: " + responseCode);

            // 读取响应内容
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // 输出响应内容
            System.out.println("Response Body: " + response.toString());

            // 断开连接
            connection.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
