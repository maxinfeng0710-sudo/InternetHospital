package com.zeroy.huamei.hospital.yanXiaoYiSession.service.Impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.huaweiyun.bos.template.HuaweiyunBOSTemplate;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.yanXiaoYiSession.entity.YanXiaoYiSession;
import com.zeroy.huamei.hospital.yanXiaoYiSession.mapper.YanXiaoYiSessionMapper;
import com.zeroy.huamei.hospital.yanXiaoYiSession.service.YanXiaoYiSessionService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.util.EntityUtils;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.HttpClients;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author MXF
 * @date 2024/7/30
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class YanXiaoYiSessionServiceImpl extends ServiceImpl<YanXiaoYiSessionMapper, YanXiaoYiSession> implements YanXiaoYiSessionService {

    private final IDoctorService doctorService;
    private final IZeroyUserinfoService zeroyUserinfoService;
    private final IRequestLogService requestLogService;
    @Autowired
    private HuaweiyunBOSTemplate huaweiyunBOSTemplate;

    @Value("${yanxiaoyi.host}")
    private String host;
    @Value("${yanxiaoyi.key}")
    private String key;

    @Override
    public Result<?> findById(String sessionId, String phone) {
//        获取当前登录的对象
        ZeroyDoctor doctor = doctorService.getByUserId(zeroyUserinfoService.getByTelephone(phone).getId());
        YanXiaoYiSession session = this.getById(sessionId);
//        拼装返回数据
        session.setSeaImg(doctor.getSeaImg());
        return Result.OK(session);
    }

    @Override
    public Result<?> getReportUrl(String sessionId) throws IOException {
        YanXiaoYiSession session = this.getById(sessionId);
        if (session == null){
            return Result.error("未查询到用户，请重试！");
        }
        String urlStr = host + session.getUId();
        HttpClient httpClient = HttpClients.createDefault();
        HttpGet httpGet = new HttpGet(urlStr);
        httpGet.setHeader("Authorization", key);
        boolean isSuccess = false;
        String responseBody = "";

        try {
            HttpResponse response = httpClient.execute(httpGet);
            int statusCode = response.getStatusLine().getStatusCode();
            log.info("code:{}", statusCode);
            responseBody = EntityUtils.toString(response.getEntity());
            log.info("Body:{}", responseBody);

            if (statusCode == 200) {
                isSuccess = true;
                JSONObject jsonObject = JSONObject.parseObject(responseBody);
                String imgStr = JSONObject.parseObject(JSONObject.parseObject(jsonObject.getString("result")).getString("session")).getString("imgReportUrl");
                return Result.OK(imgStr);
            } else {
                return Result.error("调用错误，响应码: " + statusCode + ", 响应内容: " + responseBody);
            }
        } catch (Exception e) {
            log.error("调用外部接口时发生异常", e);
            return Result.error("调用外部接口时发生异常: " + e.getMessage());
        } finally {
            requestLogService.saveYanXiaoYi(urlStr, "", responseBody, isSuccess);
        }
    }

}
