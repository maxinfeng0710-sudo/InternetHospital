package com.zeroy.huamei.hospital.api.common.demo;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.api.common.dto.RequestHeaderDTO;
import com.zeroy.huamei.hospital.api.common.util.OpenApiAES;
import com.zeroy.huamei.hospital.api.common.util.SignUtil;

import java.util.UUID;

public class Test {
    public static void main(String[] args) throws Exception {
        // 创建用户信息
        JSONObject user = new JSONObject();
        user.put("uid", "31t131413231");
        user.put("firstName", "马");
        user.put("lastName", "鑫峰");
        user.put("mobile", "18908080723");
        user.put("gender", "男");
        user.put("birthDate", "2001-07-10");

        // 创建 selectedExams 数据
        JSONArray selectedExams = new JSONArray();

        // 示例: OSDI (问卷)
        JSONObject osdi = new JSONObject();
        osdi.put("type", "q");
        osdi.put("questionnaireType", "osdi");
        osdi.put("score", 100);
        selectedExams.add(osdi);

        // 示例: TMH (泪河高度检查)
        JSONObject tmh = new JSONObject();
        JSONObject tmhData = new JSONObject();
        JSONObject leftEyeEyeData = new JSONObject();
        leftEyeEyeData.put("height", "0.10mm");
        leftEyeEyeData.put("image", "");
        JSONObject rightEyeData = new JSONObject();
        rightEyeData.put("height", "0.10mm");
        rightEyeData.put("image", "");
        tmhData.put("leftEye", leftEyeEyeData);
        tmhData.put("rightEye", rightEyeData);
        tmh.put("type", "tmh");
        tmh.put("data", tmhData);
        selectedExams.add(tmh);

        // 示例: BA (眨眼检查)
        JSONObject ba = new JSONObject();
        JSONObject baData = new JSONObject();
        JSONObject leftEyeBaData = new JSONObject();
        leftEyeBaData.put("partialBlink", new JSONObject().fluentPut("count", 10).fluentPut("image", ""));
        leftEyeBaData.put("completeBlink", new JSONObject().fluentPut("count", 10).fluentPut("image", ""));
        JSONObject rightEyeBaData = new JSONObject();
        rightEyeBaData.put("partialBlink", new JSONObject().fluentPut("count", 5).fluentPut("image", ""));
        rightEyeBaData.put("completeBlink", new JSONObject().fluentPut("count", 10).fluentPut("image", ""));
        baData.put("leftEye", leftEyeBaData);
        baData.put("rightEye", rightEyeBaData);
        ba.put("type", "ba");
        ba.put("data", baData);
        selectedExams.add(ba);

        // 示例: REA (眼红检查)
        JSONObject rea = new JSONObject();
        JSONObject reaData = new JSONObject();
        JSONObject leftEyeReaData = new JSONObject();
        leftEyeReaData.put("noiseSideGrading", 1);
        leftEyeReaData.put("classSideGrading", 1);
        leftEyeReaData.put("rednessGrading", 1);
        leftEyeReaData.put("image", "");
        JSONObject rightEyeReaData = new JSONObject();
        rightEyeReaData.put("noiseSideGrading", 1);
        rightEyeReaData.put("classSideGrading", 1);
        rightEyeReaData.put("rednessGrading", 1);
        rightEyeReaData.put("image", "");
        reaData.put("leftEye", leftEyeReaData);
        reaData.put("rightEye", rightEyeReaData);
        rea.put("type", "rea");
        rea.put("data", reaData);
        selectedExams.add(rea);

        // 示例: NITBUT (非接触泪膜时间检查)
        JSONObject nitbut = new JSONObject();
        JSONObject nitbutData = new JSONObject();
        JSONObject leftEyeNitbutData = new JSONObject();
        leftEyeNitbutData.put("video", "5311231");
        JSONObject rightEyeNitbutData = new JSONObject();
        rightEyeNitbutData.put("video", "513231231");
        nitbutData.put("leftEye", leftEyeNitbutData);
        nitbutData.put("rightEye", rightEyeNitbutData);
        nitbut.put("type", "nitbut");
        nitbut.put("data", nitbutData);
        selectedExams.add(nitbut);

        // 示例: PMA (睑缘分析检查)
        JSONObject pma = new JSONObject();
        JSONObject pmaData = new JSONObject();
        JSONObject leftEyePmaData = new JSONObject();
        leftEyePmaData.put("upperEyelid", new JSONObject().fluentPut("grade", 1).fluentPut("image", ""));
        leftEyePmaData.put("lowerEyelid", new JSONObject().fluentPut("grade", 1).fluentPut("image", ""));
        JSONObject rightEyePmaData = new JSONObject();
        rightEyePmaData.put("upperEyelid", new JSONObject().fluentPut("grade", 1).fluentPut("image", ""));
        rightEyePmaData.put("lowerEyelid", new JSONObject().fluentPut("grade", 1).fluentPut("image", ""));
        pmaData.put("leftEye", leftEyePmaData);
        pmaData.put("rightEye", rightEyePmaData);
        pma.put("type", "pma");
        pma.put("data", pmaData);
        selectedExams.add(pma);

        // 示例: CFS (角膜荧光素染色检查)
        JSONObject cfs = new JSONObject();
        JSONObject cfsData = new JSONObject();
        JSONObject leftEyeCfsData = new JSONObject();
        leftEyeCfsData.put("cornealStaining", 1);
        leftEyeCfsData.put("stainingIndex", 1);
        leftEyeCfsData.put("image", "");
        JSONObject rightEyeCfsData = new JSONObject();
        rightEyeCfsData.put("cornealStaining", 1);
        rightEyeCfsData.put("stainingIndex", 1);
        rightEyeCfsData.put("image", "");
        cfsData.put("leftEye", leftEyeCfsData);
        cfsData.put("rightEye", rightEyeCfsData);
        cfs.put("type", "cfs");
        cfs.put("data", cfsData);
        selectedExams.add(cfs);

        // 示例: FTBUT (荧光素钠染色泪膜破裂时间检查)
        JSONObject ftbut = new JSONObject();
        JSONObject ftbutData = new JSONObject();
        JSONObject leftEyeFtbutData = new JSONObject();
        leftEyeFtbutData.put("image", "leftEyeFtbutImage");
        leftEyeFtbutData.put("video", "leftEyeFtbutVideo");
        JSONObject rightEyeFtbutData = new JSONObject();
        rightEyeFtbutData.put("image", "rightEyeFtbutImage");
        rightEyeFtbutData.put("video", "rightEyeFtbutVideo");
        ftbutData.put("leftEye", leftEyeFtbutData);
        ftbutData.put("rightEye", rightEyeFtbutData);
        ftbut.put("type", "ftbut");
        ftbut.put("data", ftbutData);
        selectedExams.add(ftbut);

        // 示例: OSP (眼表拍照检查)
        JSONObject osp = new JSONObject();
        JSONObject ospData = new JSONObject();
        JSONObject leftEyeOspData = new JSONObject();
        leftEyeOspData.put("image", "leftOSP");
        JSONObject rightEyeOspData = new JSONObject();
        rightEyeOspData.put("image", "rightOSP");
        ospData.put("leftEye", leftEyeOspData);
        ospData.put("rightEye", rightEyeOspData);
        osp.put("type", "osp");
        osp.put("data", ospData);
        selectedExams.add(osp);

        // 创建 session 数据
        JSONObject session = new JSONObject();
        session.put("uid", "53123412312");
        session.put("pdfReportUrl", "51312312132");
        session.put("imgReportUrl", "14123123132131");
        session.put("timestamp", "1722844190");
        session.put("selectedExams", selectedExams);

        // 创建 body 数据
        JSONObject body = new JSONObject();
        body.put("patient", user);
        body.put("session", session);

        // 创建 header 对象
        RequestHeaderDTO header = new RequestHeaderDTO();
        header.setTimestamp(System.currentTimeMillis());
        header.setNonce(UUID.randomUUID().toString());
        header.setAppId("GafeqgafAGgqeAGvaWQFGAgageqasd");
        header.setSign(SignUtil.generateSign(header, body));

        // 编码 body 数据
        JSONObject encodeBody = new JSONObject();
        encodeBody.put("data", OpenApiAES.encode(body.toJSONString()));

        // 发送 HTTP 请求
        String host = "http://localhost:8080/jeecg-boot";
        String response = HttpRequest
                .post(host + "/openApi/receiveData")
                .headerMap(header.toMap(), true)
                .body(encodeBody.toJSONString())
                .execute().body();
        System.out.println(response);
    }



}
