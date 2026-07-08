package com.zeroy.huamei.common;


import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.faceid.v20180301.FaceidClient;
import com.tencentcloudapi.faceid.v20180301.models.IdCardVerificationRequest;
import com.tencentcloudapi.faceid.v20180301.models.IdCardVerificationResponse;
import com.tencentcloudapi.trtc.v20190722.TrtcClient;
import com.tencentcloudapi.trtc.v20190722.models.*;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TencentApiUtil {

    private static final String SECRET_ID = "";
    private static final String SECRET_KEY = "";
    private static final Long SDK_APP_ID = 1400564668L;

    private static final String TENCENT_MAP_KEY = "";

    /**
     * 核验姓名和身份证号
     *
     * @param name
     * @param cardNo
     * @return
     */
    public static String checkUserIdCard(String name, String cardNo) {
        try {
            // 实例化一个认证对象，入参需要e传入腾讯云账户secrtId，secretKey,此处还需注意密钥对的保密
            // 密钥可前往https://console.cloud.tencent.com/cam/capi网站进行获取
            Credential cred = new Credential(SECRET_ID, SECRET_KEY);
            // 实例化一个http选项，可选的，没有特殊需求可以跳过
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("faceid.tencentcloudapi.com");
            // 实例化一个client选项，可选的，没有特殊需求可以跳过
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            // 实例化要请求产品的client对象,clientProfile是可选的
            FaceidClient client = new FaceidClient(cred, "", clientProfile);
            // 实例化一个请求对象,每个接口都会对应一个request对象
            IdCardVerificationRequest req = new IdCardVerificationRequest();
            req.setIdCard(cardNo);
            req.setName(name);
            // 返回的resp是一个IdCardVerificationResponse的实例，与请求对象对应
            IdCardVerificationResponse resp = client.IdCardVerification(req);
            // 输出json格式的字符串回包
            log.info(resp.getResult());
            if (!"0".equals(resp.getResult())) {
                return resp.getDescription();
            }
        } catch (TencentCloudSDKException e) {
            log.error(e.toString());
        }
        return "ok";
    }

    /**
     * 服务端开启混流
     * 文档位置：https://console.cloud.tencent.com/api/explorer?Product=trtc&Version=2019-07-22&Action=StartMCUMixTranscode
     */
    public static boolean StartMCUMixTranscode(Long roomId, Long msgId) {
        String back;
        try {
            Credential cred = new Credential(SECRET_ID, SECRET_KEY);

            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("trtc.tencentcloudapi.com");

            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);

            TrtcClient client = new TrtcClient(cred, "ap-beijing", clientProfile);

            StartMCUMixTranscodeRequest req = new StartMCUMixTranscodeRequest();
            req.setSdkAppId(SDK_APP_ID);
            req.setRoomId(roomId);
            OutputParams outputParams1 = new OutputParams();
            outputParams1.setPureAudioStream(0L);
            outputParams1.setStreamId("mix_" + msgId);
            outputParams1.setRecordAudioOnly(0L);
            req.setOutputParams(outputParams1);

            EncodeParams encodeParams1 = new EncodeParams();
            encodeParams1.setVideoWidth(720L);
            encodeParams1.setVideoHeight(1280L);
            encodeParams1.setVideoBitrate(1560L);
            encodeParams1.setVideoFramerate(15L);
            encodeParams1.setVideoGop(2L);
            encodeParams1.setBackgroundColor(0L);
            encodeParams1.setAudioSampleRate(48000L);
            encodeParams1.setAudioBitrate(64L);
            encodeParams1.setAudioChannels(2L);
            req.setEncodeParams(encodeParams1);

            LayoutParams layoutParams1 = new LayoutParams();
            layoutParams1.setTemplate(0L);
            req.setLayoutParams(layoutParams1);

            StartMCUMixTranscodeResponse resp = client.StartMCUMixTranscode(req);
            back = StartMCUMixTranscodeResponse.toJsonString(resp);
        } catch (TencentCloudSDKException e) {
            log.error(e.getMessage(), e);
            log.info("请求远端混流[" + roomId + "] 异常：" + e);
            return false;
        }
        log.info("请求远端混流[" + roomId + "] 正常：" + back);
        return true;
    }

    /**
     * 结束云端混流
     */
    public static boolean StopMCUMixTranscode(Long roomId) {
        String back;
        try {
            Credential cred = new Credential(SECRET_ID, SECRET_KEY);

            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("trtc.tencentcloudapi.com");

            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);

            TrtcClient client = new TrtcClient(cred, "ap-beijing", clientProfile);

            StopMCUMixTranscodeRequest req = new StopMCUMixTranscodeRequest();
            req.setSdkAppId(SDK_APP_ID);
            req.setRoomId(roomId);

            StopMCUMixTranscodeResponse resp = client.StopMCUMixTranscode(req);
            back = StopMCUMixTranscodeResponse.toJsonString(resp);
        } catch (TencentCloudSDKException e) {
            log.info("结束远端混流[" + roomId + "] 异常：" + e);
            return false;
        }
        log.info("结束远端混流[" + roomId + "] 正常：" + back);
        return true;
    }

    // 文档位置：https://lbs.qq.com/service/webService/webServiceGuide/webServiceGcoder
    public static String address(String lng, String lat) throws Exception {

        String url = "https://api.map.baidu.com/reverse_geocoding/v3?coordtype=bd09ll" +
                "&ret_coordtype=bd09ll&radius=1000&ak="+TENCENT_MAP_KEY+"&sn=&" +
                "output=json&callback=function%20()%20%7B%7D&extensions_poi=1&" +
                "extensions_road=false&extensions_town=false&language=zh-CN&language_auto=0&location=" +
                lat+"," + lng;
        String res = HttpUtil.get(url);

        if (StrUtil.isBlank(res) || !(JSON.parse(res) instanceof JSONObject)) {
            log.error("获取地址失败，{}", res);
            throw new Exception("获取地址失败");
        }
        JSONObject response = JSON.parseObject(res);
        if (response.getIntValue("status") != 0) {
            log.error("获取地址失败，{}", res);
            throw new Exception("获取地址失败");
        }
        return response.getJSONObject("result").getString("formatted_address");
    }

    public static String addressProvince(String lng, String lat) throws Exception {

        String url = "https://api.map.baidu.com/reverse_geocoding/v3?coordtype=bd09ll" +
                "&ret_coordtype=bd09ll&radius=1000&ak="+TENCENT_MAP_KEY+"&sn=&" +
                "output=json&callback=function%20()%20%7B%7D&extensions_poi=1&" +
                "extensions_road=false&extensions_town=false&language=zh-CN&language_auto=0&location=" +
                lat+", " + lng;
        String res = HttpUtil.get(url);

        if (StrUtil.isBlank(res) || !(JSON.parse(res) instanceof JSONObject)) {
            log.error("获取地址失败，{}", res);
            throw new Exception("获取地址失败");
        }
        JSONObject response = JSON.parseObject(res);
        if (response.getIntValue("status") != 0) {
            log.error("获取地址失败，{}", res);
            throw new Exception("获取地址失败");
        }
        JSONObject jsonObject= response.getJSONObject("result");
        return  jsonObject.getJSONObject("addressComponent").getString("province");
    }

    public static void main(String[] args) throws Exception {
        System.out.println(geocoderCode("116.44355", "39.9219"));
    }

    /**
     * 根据经纬度 获取 行政区划代码 (adcode = 你要的 CODE)
     * @param longitude 经度 116.xxx
     * @param latitude  纬度 39.xxx
     * @return adcode 如 110107（石景山区）
     */
    public static String geocoderCode(String longitude, String latitude) {
        log.info("逆地理编码经纬度：longitude={}, latitude={}", longitude, latitude);

        // ===================== 核心URL（干净、无callback、无空格） =====================
        String url = "https://api.map.baidu.com/reverse_geocoding/v3?"
                + "ak=" + TENCENT_MAP_KEY
                + "&output=json"           // 必须是json，不能有callback
                + "&coordtype=bd09ll"      // 坐标类型（国测局）
                + "&location=" + latitude + "," + longitude; // 关键：无空格
        // ==========================================================================

        // 发起请求
        String str = HttpUtil.get(url);
        log.info("百度地图返回结果：{}", str);
        JSONObject  response = JSON.parseObject(str);
        // ===================== 直接取出 地区CODE（adcode） =====================
        String adcode = "";
        if (response != null && "0".equals(response.getString("status"))) {
            JSONObject result = response.getJSONObject("result");
            JSONObject addressComponent = result.getJSONObject("addressComponent");
            adcode = addressComponent.getString("adcode"); // 这就是你要的 CODE
            log.info("获取到地区CODE：{}", adcode);
        }
        // ====================================================================

        return adcode;
    }
}
