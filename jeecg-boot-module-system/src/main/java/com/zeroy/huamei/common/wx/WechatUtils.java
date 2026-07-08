package com.zeroy.huamei.common.wx;


import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.common.AesUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.SpringContextHolder;
import org.jetbrains.annotations.Nullable;


/**
 * 小程序相关后端操作
 *
 * @author Zeroy
 */
@Slf4j
public class WechatUtils {

    // 文档位置：https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/qrcode-link/url-scheme/generateScheme.html
    public static String generateScheme(String query, String path, WeChatBizType type) throws Exception {
        JSONObject res = getScheme(query, path, type);
        int errCode = res.getIntValue("errcode");
        // 如果错误码是40001，则刷新token并重试一次
        if (errCode == 40001) {
            WeChatTokenFactory.resetToken(type);
            res = getScheme(query, path, type);
            errCode = res.getIntValue("errcode");
        }
        if (errCode != 0) {
            log.error("微信接口生成scheme失败，{}", res.toJSONString());
            throw new Exception("微信接口生成scheme失败，" + res.toJSONString());
        }
        log.info("generateScheme接口返回：{}", res.toJSONString());
        return res.getString("openlink");
    }

    private static JSONObject getScheme(String query, String path, WeChatBizType type) throws Exception {
        String url = "https://api.weixin.qq.com/wxa/generatescheme?access_token=" + WeChatTokenFactory.getToken(type);
        JSONObject body = new JSONObject();
        JSONObject jump = new JSONObject();
        // 通过 scheme 码进入的小程序页面路径，必须是已经发布的小程序存在的页面，不可携带 query。path 为空时会跳转小程序主页。
        if (StrUtil.isNotBlank(path)) {
            jump.put("path", path);
        } else {
            jump.put("path", "/pages/login/login");
        }
        // 通过 scheme 码进入小程序时的 query，最大1024个字符，只支持数字，大小写英文以及部分特殊字符：`!#$&'()*+,/:;=?@-._~%``
        jump.put("query", "query=" + query);
        // 默认值"release"。要打开的小程序版本。正式版为"release"，体验版为"trial"，开发版为"develop"，仅在微信外打开时生效。
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") || activeProfiles.equals("test")) {
            jump.put("env_version", "trial");
        } else if (activeProfiles.equals("prod")) {
            jump.put("env_version", "release");
        }

        body.put("jump_wxa", jump);
        String resp = HttpUtil.post(url, body.toJSONString());
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            log.error("微信接口生成scheme失败，{}", resp);
            throw new Exception("微信接口生成scheme失败，" + resp);
        }
        return JSONObject.parseObject(resp);
    }

    public static String codeToPhone(String code, WeChatBizType type) throws Exception {
        JSONObject body = new JSONObject();
        body.put("code", code);
        JSONObject res = getPhone(type, body);
        int errCode = res.getIntValue("errcode");
        // 如果错误码是40001，则刷新token并重试一次
        if (errCode == 40001) {
            WeChatTokenFactory.resetToken(type);
            res = getPhone(type, body);
            errCode = res.getIntValue("errcode");
        }
        if (errCode != 0) {
            log.error("微信接口code换phone失败，{}", res.toJSONString());
            throw new Exception("微信接口code换phone失败，" + res.toJSONString());
        }
        log.info("codeToPhone接口返回：{}", res.toJSONString());
        return res.getJSONObject("phone_info").getString("phoneNumber");
    }

    private static JSONObject getPhone(WeChatBizType type, JSONObject body) throws Exception {
        String url = "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=" + WeChatTokenFactory.getToken(type);
        String resp = HttpUtil.post(url, body.toJSONString());
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            log.error("微信接口code换phone失败，{}", resp);
            throw new Exception("微信接口code换phone失败，" + resp);
        }
        return JSONObject.parseObject(resp);
    }

    public static JSONObject decodePatientInfo(String encryptedData, String iv, String code) {
        //2、对encryptedData加密数据进行AES解密
        try {
            String result = AesUtil.decrypt(encryptedData, code, iv, "UTF-8");
            if (null != result && result.length() > 0) {
                return JSONObject.parseObject(result);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String codeToOpenId(String code, WeChatBizType type) throws Exception {//授权（必填）
        JSONObject res = getOpenId(code, type);
        int errCode = res.getIntValue("errcode");
        // 如果错误码是40001，则刷新token并重试一次
        if (errCode == 40001) {
            WeChatTokenFactory.resetToken(type);
            res = getOpenId(code, type);
            errCode = res.getIntValue("errcode");
        }
        if (errCode != 0) {
            log.error("微信接口code换phone失败，{}", res.toJSONString());
            throw new Exception("微信接口code换phone失败，" + res.toJSONString());
        }
        if (!res.containsKey("openid")) {
            log.error("微信接口code换openId失败，{}", res.toJSONString());
            throw new Exception("微信接口code换openId失败，" + res.toJSONString());
        }
        log.info("codeToOpenId接口返回：{}", res.toJSONString());
        return res.getString("openid");
    }

    private static JSONObject getOpenId(String code, WeChatBizType type) throws Exception {
        String grant_type = "authorization_code";
        //1、向微信服务器 使用登录凭证 code 获取 session_key 和 openid
        //请求参数
        String params = "appid=" + WeChatTokenFactory.getId(type) + "&secret=" + WeChatTokenFactory.getSecret(type) + "&js_code=" + code + "&grant_type=" + grant_type;
        log.info("params:{}", params);
        //发送请求
        String url = "https://api.weixin.qq.com/sns/jscode2session?" + params;
        String resp = HttpUtil.get(url);
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            log.error("微信接口code换openId失败，{}", resp);
            throw new Exception("微信接口code换openId失败，" + resp);
        }
        JSONObject res = JSONObject.parseObject(resp);
        return res;
    }

    // 文档位置：https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/qrcode-link/qr-code/getUnlimitedQRCode.html
    public static byte[] getQrcode(String page, String scene, WeChatBizType type) throws Exception {
        String url = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=" + WeChatTokenFactory.getToken(type);

        JSONObject body = new JSONObject();
        body.put("page", page);
        body.put("scene", scene);
        body.put("check_path", true);
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") || activeProfiles.equals("test")) {
            body.put("env_version", "trial");
        } else if (activeProfiles.equals("prod")) {
            body.put("env_version", "release");
        }
        HttpResponse response = HttpUtil.createPost(url).body(body.toJSONString()).execute();
        // 如果body是json，说明接口返回了异常情况
        if (StrUtil.isBlank(response.body()) && JSON.parse(response.body()) instanceof JSONObject) {
            JSONObject res = JSONObject.parseObject(response.body());
            int errCode = res.getIntValue("errcode");
            // 如果错误码是40001，则刷新token并重试一次
            if (errCode == 40001) {
                WeChatTokenFactory.resetToken(type);
                url = "https://api.weixin.qq.com/wxa/getwxacodeunlimit?access_token=" + WeChatTokenFactory.getToken(type);
                response = HttpUtil.createPost(url).body(body.toJSONString()).execute();
            }
        }
        return response.bodyBytes();
    }

    // 文档位置：https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/mp-message-management/subscribe-message/sendMessage.html
    public static void sendSubscribe(SubscribeType type, String openId, String page) {
        try {
            JSONObject res = sendSubscribe1(type, openId, page);
            int errCode = res.getIntValue("errcode");
            // 如果错误码是40001，则刷新token并重试一次
            if (errCode == 40001) {
                WeChatTokenFactory.resetToken(WeChatBizType.PATIENT);
                res = sendSubscribe1(type, openId, page);
            }
            log.info("sendSubscribe接口返回：{}", res.toJSONString());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    // 文档位置：https://developers.weixin.qq.com/miniprogram/dev/OpenApiDoc/mp-message-management/subscribe-message/sendMessage.html
    public static void sendPersonSubscribe(SubscribeType type, String openId, String page, String name) {
        try {
            JSONObject res = sendPersonSubscribe1(type, openId, page, name);
            int errCode = res.getIntValue("errcode");
            // 如果错误码是40001，则刷新token并重试一次
            if (errCode == 40001) {
                if (type == SubscribeType.REMINDERSPERSON) {
                    WeChatTokenFactory.resetToken(WeChatBizType.PATIENT);
                }else if(type == SubscribeType.DOCTORPERSON){
                    WeChatTokenFactory.resetToken(WeChatBizType.DOCTOR);
                }else if(type == SubscribeType.WITHRECEPTIONREMINDERS){
                    WeChatTokenFactory.resetToken(WeChatBizType.DOCTOR);
                }else if(type == SubscribeType.REMINDERTOBEREVIEWED){
                    WeChatTokenFactory.resetToken(WeChatBizType.DOCTOR);
                }
                res = sendPersonSubscribe1(type, openId, page, name);
            }
            log.info("sendSubscribe接口返回：{}", res.toJSONString());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @Nullable
    private static JSONObject sendSubscribe1(SubscribeType type, String openId, String page) throws Exception {
        String url = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=";
        try {
            url += WeChatTokenFactory.getToken(WeChatBizType.PATIENT);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw e;
        }

        JSONObject data = new JSONObject();
        JSONObject thing2 = new JSONObject();
        JSONObject thing4 = new JSONObject();
        if (type == SubscribeType.INTERROGATION) {
            thing2.put("value", "医生接诊提醒");
            thing4.put("value", "医生已接诊，点击进入问诊间");
        } else if (type == SubscribeType.PRESCRIPTION) {
            thing2.put("value", "处方审核通过");
            thing4.put("value", "处方已开具，点击去购药");
        } else if (type == SubscribeType.REFUND) {
            thing2.put("value", "退款提醒");
            thing4.put("value", "您申请的问诊已退款，问诊自动结束");
        } else if (type == SubscribeType.REMINDER) {
            thing2.put("value", "用药提醒");
            thing4.put("value", "到吃药时间了，记得及时服药");
        }

        data.put("thing2", thing2);
        data.put("thing4", thing4);

        JSONObject body = new JSONObject();
        body.put("template_id", "5wD0v-SCgCOT3BrHh7ubeIPzCsBVPVb-itB087cSsbw");
        body.put("touser", openId);
        body.put("lang", "zh_CN");
        body.put("data", data);
        body.put("page", page);

        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") || activeProfiles.equals("test")) {
            body.put("miniprogram_state", "trial");
        } else if (activeProfiles.equals("prod")) {
            body.put("miniprogram_state", "formal");
        }
        String resp = HttpUtil.post(url, body.toJSONString());
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            log.error("微信接口code换openId失败，{}", resp);
            throw new Exception(resp);
        }
        return JSONObject.parseObject(resp);
    }

    @Nullable
    private static JSONObject sendPersonSubscribe1(SubscribeType type, String openId, String page, String name) throws Exception {
        String url = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=";
        try {
            if (type == SubscribeType.REMINDERSPERSON) {
                url += WeChatTokenFactory.getToken(WeChatBizType.PATIENT);
            }else if(type == SubscribeType.DOCTORPERSON){
                url += WeChatTokenFactory.getToken(WeChatBizType.DOCTOR);
            }else if(type == SubscribeType.WITHRECEPTIONREMINDERS){
                url += WeChatTokenFactory.getToken(WeChatBizType.DOCTOR);
            }else if(type == SubscribeType.REMINDERTOBEREVIEWED){
                url += WeChatTokenFactory.getToken(WeChatBizType.DOCTOR);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw e;
        }

        JSONObject data = new JSONObject();
        JSONObject thing2 = new JSONObject();
        JSONObject thing4 = new JSONObject();
        if (type == SubscribeType.REMINDERSPERSON) {
            thing2.put("value", "医生回复提醒");
            thing4.put("value", name + "医生回复了您");
        }else if(type == SubscribeType.DOCTORPERSON){
            thing2.put("value", "患者回复提醒");
            thing4.put("value", name + "患者回复了您");
        }else if(type == SubscribeType.WITHRECEPTIONREMINDERS){
            thing2.put("value", "待接诊提醒");
            thing4.put("value", "请您及时接诊");
        }else if(type == SubscribeType.REMINDERTOBEREVIEWED){
            JSONObject thing1 = new JSONObject();
            thing1.put("value", "待审方提醒");
            thing4.put("value", "请您及时审核处方");
            data.put("thing1", thing1);
        }

        data.put("thing2", thing2);
        data.put("thing4", thing4);

        JSONObject body = new JSONObject();
        if (type == SubscribeType.REMINDERSPERSON) {
            body.put("template_id", "5wD0v-SCgCOT3BrHh7ubeIPzCsBVPVb-itB087cSsbw");
        }else if(type == SubscribeType.DOCTORPERSON){
            body.put("template_id", "mREmfA8Luut8bpmA74o-WVyts7o8NU28MW86mIUAHM0");
        }else if(type == SubscribeType.WITHRECEPTIONREMINDERS){
            body.put("template_id", "mREmfA8Luut8bpmA74o-WVyts7o8NU28MW86mIUAHM0");
        }else if(type == SubscribeType.REMINDERTOBEREVIEWED){
            body.put("template_id", "L1cN0RbbOb56DWQlfzsaGpNOSDjogdpFyNbcbLMYyU4");
        }
        body.put("touser", openId);
        body.put("lang", "zh_CN");
        body.put("data", data);
        body.put("page", page);

        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") || activeProfiles.equals("test")) {
            body.put("miniprogram_state", "trial");
        } else if (activeProfiles.equals("prod")) {
            body.put("miniprogram_state", "formal");
        }
        String resp = HttpUtil.post(url, body.toJSONString());
        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            log.error("微信接口code换openId失败，{}", resp);
            throw new Exception(resp);
        }
        return JSONObject.parseObject(resp);
    }
}
