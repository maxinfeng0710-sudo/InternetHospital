package com.zeroy.huamei.common;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;

@Slf4j
public class QiMoUtil {

    private static CloseableHttpClient httpClient;

    static {
        PoolingHttpClientConnectionManager cm = new PoolingHttpClientConnectionManager();
        cm.setMaxTotal(100);
        cm.setDefaultMaxPerRoute(20);
        cm.setDefaultMaxPerRoute(50);
        httpClient = HttpClients.custom().setConnectionManager(cm).build();
    }

    /**
     * 七陌语音通知、齿科消息通知
     *
     * @param mobile  用户手机号
     * @param content 语音播报内容
     * @return
     */
    public static JSONObject call(String mobile, String content) {
        CloseableHttpResponse response = null;
        BufferedReader in;
        String result = "";
        try {

            String dateStr = DateUtil.format(new Date(), "yyyyMMddHHmmss");
            final String text = "N00000047835:" + dateStr;
            log.info(text);

            String encodedText = Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
            System.out.println(encodedText);

            String sig = "N000000478356fadded0-38f9-11eb-8c1a-178693e1fab4" + dateStr;
            sig = stringToMD5(sig).toUpperCase();
            //sig = "1EA331F0CA7BD629099B2951D33EAE26";
            log.info(sig);

            HttpPost httpPost = new HttpPost("http://apis.7moor.com/v20160818/webCall/webCall/N00000047835?sig=" + sig);
            RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(30000).setConnectionRequestTimeout(30000).setSocketTimeout(30000).build();
            httpPost.setConfig(requestConfig);
            httpPost.addHeader("Content-type", "application/json; charset=utf-8");
            httpPost.setHeader("Accept", "application/json");
            httpPost.setHeader("Authorization", encodedText);

            // 4.请求体
            JSONObject body = new JSONObject();
            body.put("Action","Webcall");
            body.put("ServiceNo","0101119260");
            body.put("Exten",mobile);
            body.put("Variable","text:"+content);
            httpPost.setEntity(new StringEntity(body.toJSONString(),StandardCharsets.UTF_8));
            log.info("Qimo body:{}", body.toJSONString());

            response = httpClient.execute(httpPost);
            in = new BufferedReader(new InputStreamReader(response.getEntity().getContent()));
            StringBuffer sb = new StringBuffer("");
            String line = "";
            String NL = System.getProperty("line.separator");
            while ((line = in.readLine()) != null) {
                sb.append(line + NL);
            }
            in.close();
            result = sb.toString();
            log.info(result);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (null != response) {
                    response.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return JSONObject.parseObject(result);
    }

    private static String stringToMD5(String plainText) {
        byte[] secretBytes = null;
        try {
            secretBytes = MessageDigest.getInstance("md5").digest(plainText.getBytes());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("没有这个md5算法！");
        }
        String md5code = new BigInteger(1, secretBytes).toString(16);
        for (int i = 0; i < 32 - md5code.length(); i++) {
            md5code = "0" + md5code;
        }
        return md5code;
    }
}
