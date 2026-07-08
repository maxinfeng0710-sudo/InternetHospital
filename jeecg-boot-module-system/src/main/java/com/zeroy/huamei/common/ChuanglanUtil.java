package com.zeroy.huamei.common;

import com.alibaba.fastjson.JSON;
import com.zeroy.huamei.common.chuanglan.RpcBaseResponseResult;
import com.zeroy.huamei.common.chuanglan.SmsSendRequest;
import com.zeroy.huamei.common.chuanglan.SmsSendResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;


/**
 * 创蓝短信接口
 * @author Zeroy
 *
 */
@Slf4j
public class ChuanglanUtil {


    private static final String ACCOUNT = "N0710072";
    private static final String PASSWORD = "bRizwyjUXC0d15";
	private static final String COMPANY = "【浩瀚众康】";
	
	public static RpcBaseResponseResult sendSMSByPhone(String msg, String phone) {
		//短信发送的URL 请登录zz.253.com 获取完整的URL接口信息
        String smsSingleRequestServerUrl = "https://smssh1.253.com/msg/send/json";
        //状态报告
        String report= "true";
        RpcBaseResponseResult result = new RpcBaseResponseResult();
 
        try {
			SmsSendRequest smsSingleRequest = new SmsSendRequest(ACCOUNT, PASSWORD, COMPANY + msg, phone,report);
 
            String requestJson = JSON.toJSONString(smsSingleRequest);
 
            log.info("before request string is: " + requestJson);
 
            String response = sendSmsByPost(smsSingleRequestServerUrl, requestJson);

			log.info("response after request result is :" + response);
 
            SmsSendResponse smsSingleResponse = JSON.parseObject(response, SmsSendResponse.class);

			log.info("response toString is :" + smsSingleResponse);
 
            result.setStatus(Integer.parseInt(smsSingleResponse.getCode())); // 状态码
            result.setMessage(smsSingleResponse.getErrorMsg()); // 状态码说明（成功返回空）
            result.setData(smsSingleRequest.getMsg());
        } catch (Exception e){
            e.printStackTrace();
            result.setStatus(RpcBaseResponseResult.STATUS_ERROR);
            result.setMessage("系统错误...");
        }
        return result;
    }

	public static void main(String[] args) {
		String msg = "【浩瀚众康】你好";
		sendSMSByPhone(msg, "18515373231");
	}

	
	private static String sendSmsByPost(String path, String postContent) {
		 URL url = null;
	        try {
	            url = new URL(path);
	            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
	            httpURLConnection.setRequestMethod("POST");// 提交模式
	            httpURLConnection.setConnectTimeout(10000);//连接超时 单位毫秒
	            httpURLConnection.setReadTimeout(10000);//读取超时 单位毫秒
	            // 发送POST请求必须设置如下两行
	            httpURLConnection.setDoOutput(true);
	            httpURLConnection.setDoInput(true);
	            httpURLConnection.setRequestProperty("Charset", "UTF-8");
	            httpURLConnection.setRequestProperty("Content-Type", "application/json");
	 
//				PrintWriter printWriter = new PrintWriter(httpURLConnection.getOutputStream());
//				printWriter.write(postContent);
//				printWriter.flush();
	 
	            httpURLConnection.connect();
	            OutputStream os=httpURLConnection.getOutputStream();
	            os.write(postContent.getBytes("UTF-8"));
	            os.flush();
	 
	            StringBuilder sb = new StringBuilder();
	            int httpRspCode = httpURLConnection.getResponseCode();
	            if (httpRspCode == HttpURLConnection.HTTP_OK) {
	                // 开始获取数据
	                BufferedReader br = new BufferedReader(
	                        new InputStreamReader(httpURLConnection.getInputStream(), "utf-8"));
	                String line = null;
	                while ((line = br.readLine()) != null) {
	                    sb.append(line);
	                }
	                br.close();
	                return sb.toString();
	 
	            }
	 
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	     return null;
	}
}

