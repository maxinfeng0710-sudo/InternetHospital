package com.zeroy.huamei.hospital.rpc.jiuzt.util;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpRequest;
import org.apache.http.HttpStatus;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.config.SocketConfig;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.conn.ssl.DefaultHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.HttpContext;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * @author lty
 */
@Slf4j
public class HttpsUtil {

    private static CloseableHttpClient httpsClient = null;

    /**
     * 最大连接数
     */
    private static final int MAX_CONNECTION = 1000;

    /**
     * 每个route能使用的最大连接数，一般和MAX_CONNECTION取值一样
     */
    private static final int MAX_CONCURRENT_CONNECTIONS = 1000;

    /**
     * 建立连接的超时时间，单位毫秒
     */
    private static final int CONNECTION_TIME_OUT = 3000;

    /**
     * 请求超时时间，单位毫秒
     */
    private static final int REQUEST_TIME_OUT = 10000;

    /**
     * 最大失败重试次数
     */
    private static final int MAX_FAIL_RETRY_COUNT = 3;

    /**
     * 请求配置，可以复用
     */
    private static RequestConfig requestConfig;

    static {
        SocketConfig socketConfig = SocketConfig.custom()
                .setSoTimeout(REQUEST_TIME_OUT).setSoKeepAlive(true)
                .setTcpNoDelay(true).build();

        requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(CONNECTION_TIME_OUT)
                .setSocketTimeout(REQUEST_TIME_OUT)
                .setConnectTimeout(CONNECTION_TIME_OUT).build();
        /**
         * 每个默认的 ClientConnectionPoolManager 实现将给每个route创建不超过2个并发连接，最多20个连接总数。
         */
        PoolingHttpClientConnectionManager connManager = new PoolingHttpClientConnectionManager();
        connManager.setMaxTotal(MAX_CONNECTION);
        connManager.setDefaultMaxPerRoute(MAX_CONCURRENT_CONNECTIONS);
        connManager.setDefaultSocketConfig(socketConfig);

        try {
            SSLContext sslcontext = null;
            sslcontext = SSLContexts.custom().build();
            sslcontext.init(null,
                    new X509TrustManager[]{new HttpsTrustManager()},
                    new SecureRandom());
            SSLConnectionSocketFactory factory = new SSLConnectionSocketFactory(
                    sslcontext,
                    new DefaultHostnameVerifier());
            httpsClient = HttpClients.custom()
                    .setConnectionManager(connManager)
                    .setRetryHandler(new MyHttpRequestRetryHandler())
                    .setSSLSocketFactory(factory).build();
        } catch (Exception e) {
            log.error("构建https-client失败", e);
        }

    }

    /**
     * 请求重试处理器
     */
    private static class MyHttpRequestRetryHandler implements
            HttpRequestRetryHandler {

        @Override
        public boolean retryRequest(IOException exception, int executionCount,
                                    HttpContext context) {
            if (executionCount >= MAX_FAIL_RETRY_COUNT) {
                return false;
            }

            if (exception instanceof InterruptedIOException) {
                // 超时
                return false;
            }
            if (exception instanceof UnknownHostException) {
                // 未知主机
                return false;
            }
            if (exception instanceof ConnectTimeoutException) {
                // 连接被拒绝
                return false;
            }
            if (exception instanceof SSLException) {
                // SSL handshake exception
                return false;
            }

            HttpClientContext clientContext = HttpClientContext.adapt(context);
            HttpRequest request = clientContext.getRequest();
            boolean idempotent = !(request instanceof HttpEntityEnclosingRequest);
            if (idempotent) {
                // 如果请求被认为是幂等的，则重试
                return true;
            }

            return false;
        }
    }

    /**
     * https协议发送数据，json格式参数
     *
     * @param url
     * @param params
     * @param headers
     * @return
     */
    public static JSONObject httpsPostJson(
            String url,
            JSONObject params,
            JSONObject headers) {
        if (httpsClient != null) {
            return postJson(url, params, headers, httpsClient);
        } else {
            JSONObject result = new JSONObject();
            result.put("success", false);
            //内部错误
            result.put("code", -1);
            result.put("msg", "httpsClient对象为空");
            return result;
        }
    }

    /**
     * https协议发送数据，json格式参数
     *
     * @param url
     * @param params
     * @return
     */
    public static JSONObject httpsPostJson(
            String url,
            JSONObject params) {
        if (httpsClient != null) {
            return postJson(url, params, null, httpsClient);
        } else {
            JSONObject result = new JSONObject();
            result.put("success", false);
            //内部错误
            result.put("code", -1);
            result.put("msg", "httpsClient对象为空");
            return result;
        }
    }

    /**
     * 参数体以json格式发送post请求
     *
     * @param url
     * @param params
     * @param headers
     * @return
     */
    private static JSONObject postJson(
            String url,
            JSONObject params,
            JSONObject headers,
            CloseableHttpClient client) {
        //返回结果
        JSONObject result = new JSONObject();

        CloseableHttpResponse response = null;
        try {
            /**url**/
            URIBuilder uriBuilder = new URIBuilder(url);
            HttpPost httpPost = new HttpPost(uriBuilder.build());

            /**header部分**/
            if (headers != null) {
                // 添加请求首部
                for (String key : headers.keySet()) {
                    String value = headers.getString(key);
                    httpPost.addHeader(key, value);
                }
            }

            /** json参数部分**/
            if (params != null) {
                //解决中文乱码问题
                StringEntity entity = new StringEntity(params.toJSONString(),
                        "utf-8");
                entity.setContentEncoding("UTF-8");
                entity.setContentType("application/json");
                httpPost.setEntity(entity);
            }

            /**发送**/
            //通用配置
            httpPost.setConfig(requestConfig);
            // 执行请求
            response = client.execute(httpPost);
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                String resultData = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                result = JSONObject.parseObject(resultData);
                log.info("post请求成功，url:" + url + "msg:" + resultData);
                return result;
            } else {
                result.put("success", false);
                result.put("code", response.getStatusLine().getStatusCode());
                result.put("msg", response.getStatusLine().getReasonPhrase());
                log.error("post请求失败，url:" + url + "," + response.getStatusLine().getStatusCode() + "msg:" + response.getStatusLine().getReasonPhrase());
                return result;
            }

        } catch (ConnectTimeoutException e) {
            String msg = "接口请求超时！";
            log.error(msg, e);
            result.put("success", false);
            result.put("code", -1);
            result.put("msg", msg);
            return result;
        } catch (Exception e) {
            String msg = "调用PostJson失败";
            log.error(msg, e);
            result.put("success", false);
            result.put("code", -1);
            result.put("msg", msg);
            return result;
        } finally {
            if (response != null) {
                try {
                    response.close();
                } catch (IOException exception) {
                    log.error(exception.getMessage(), exception);
                }
            }
        }
    }

}
