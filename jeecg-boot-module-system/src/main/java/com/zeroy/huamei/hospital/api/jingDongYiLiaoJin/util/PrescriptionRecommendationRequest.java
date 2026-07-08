package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.CalcuOrderDaysResponse;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.DrugInfoResponse;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class PrescriptionRecommendationRequest {


    //处方用法用量推荐 API 接口
    public static DrugInfoResponse.DrugDetail prescRecom(JSONObject requestBody) {
        try {
            String apiUrl = "https://api.zuoshouyisheng.com/drug/presc_recom";
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("apikey", "TsDHqcgfGY5cEWFOt1vrR2Fv0Houmczo");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = requestBody.toString().getBytes("UTF-8");
                os.write(input, 0, input.length);
            }
            int responseCode = conn.getResponseCode();
            log.info("Response Code: " + responseCode);
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                    String responseString = response.toString();
                    ObjectMapper objectMapper = new ObjectMapper();

                    // 反序列化 JSON 字符串为 Java 对象
                    DrugInfoResponse drugInfoResponse = objectMapper.readValue(responseString, DrugInfoResponse.class);
                    log.info("左医: " + drugInfoResponse.toString());
                    if(drugInfoResponse.getStatus() == 0){
                        DrugInfoResponse.Drug drug1 = drugInfoResponse.getResult().get(0);
                        DrugInfoResponse.DrugDetail drugDetail = drug1.getDrugs().get(0);
                        log.info("左医智能用法调用成功");
                        return drugDetail;
                    }
                }
            } else {
                log.info("左医智能用法调用失败");
            }
            conn.disconnect();
        } catch (Exception e) {
            log.error("左医智能用法调用失败");
        }
        return new DrugInfoResponse.DrugDetail();
    }

    //处方用药天数推荐 API 接口
    public static CalcuOrderDaysResponse.Drug calcuOrderDays(JSONObject requestBody) {
        try {
            String apiUrl = "https://api.zuoshouyisheng.com/drug/calcu_order_days";
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("apikey", "TsDHqcgfGY5cEWFOt1vrR2Fv0Houmczo");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = requestBody.toString().getBytes("UTF-8");
                os.write(input, 0, input.length);
            }
            int responseCode = conn.getResponseCode();
            log.info("Response Code: " + responseCode);
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                    String responseString = response.toString();
                    ObjectMapper objectMapper = new ObjectMapper();

                    // 反序列化 JSON 字符串为 Java 对象
                    CalcuOrderDaysResponse drugInfoResponse = objectMapper.readValue(responseString, CalcuOrderDaysResponse.class);
                    log.info("左医: " + drugInfoResponse.toString());
                    if(drugInfoResponse.getStatus() == 0){
                        CalcuOrderDaysResponse.Drug drug1 = drugInfoResponse.getResult().getDrugs().get(0);
                        log.info("处方用药天数推荐调用成功");
                        return drug1;
                    }
                }
            } else {
                log.info("处方用药天数推荐调用失败");
            }
            conn.disconnect();
        } catch (Exception e) {

            log.error("处方用药天数推荐调用失败" + e.getMessage());
        }
        return new CalcuOrderDaysResponse.Drug();
    }


    //替换苏州AI-智能用法用量
    public static CalcuOrderDaysResponse.Drug  mergeCalls(JSONObject requestBody) {
        CalcuOrderDaysResponse.Drug drug = zyReplica(requestBody);
        if(drug != null){
            return drug;
        } else {
            log.info("获取数据失败");
            return new CalcuOrderDaysResponse.Drug();
        }
    }

    //合并调用
    public static CalcuOrderDaysResponse.Drug  mergeCallsZy(JSONObject requestBody) {
        DrugInfoResponse.DrugDetail drugDetail = prescRecom(requestBody);
        if(drugDetail != null){
            JSONObject calcuOrder = new JSONObject();
            calcuOrder.put("app_id", "TsDHqcgfGY5cEWFOt1vrR2Fv0Houmczo");
            JSONArray drugs = new JSONArray();
            JSONObject drug1 = new JSONObject();
            drug1.put("name", drugDetail.getName());
            drug1.put("delivery", drugDetail.getDelivery());
            drug1.put("single_dose", String.valueOf(drugDetail.getSingleDose()));
            drug1.put("single_unit", drugDetail.getSingleUnit());
            drug1.put("frequency", drugDetail.getFrequency());
            drug1.put("order_quality",String.valueOf(drugDetail.getOrderQuality()));
            drug1.put("order_unit", drugDetail.getOrderUnit());
            drug1.put("size", drugDetail.getSize());
            drugs.put(drug1);
            calcuOrder.put("drugs", drugs);
            CalcuOrderDaysResponse.Drug drug = calcuOrderDays(calcuOrder);
            drug.setSingleUnit(drugDetail.getSingleUnit());
            String singleDose =drugDetail.getSingleDose();
            if("适量".equals(singleDose)){
                drug.setSingleDose("1");
            } else {
                drug.setSingleDose(singleDose);
            }
            drug.setDelivery(drugDetail.getDelivery());
            drug.setFrequency(drugDetail.getFrequency());
            return drug;
        } else {
            log.info("获取数据失败");
            return new CalcuOrderDaysResponse.Drug();
        }
    }

    public static CalcuOrderDaysResponse.Drug zyReplica(JSONObject requestBody) {
        try {
            String apiUrl = requestBody.getString("url");
            HttpResponse response = HttpRequest.post(apiUrl)
                    .header("apiKey", requestBody.getString("app_id"))
                    .body(requestBody.toString())
                    .execute();
            if (response.isOk()) {
                log.info("处方用药天数推荐调用成功");
                log.info(response.body());
                JSONObject jsonObject = JSONObject.parseObject(response.body());
                com.alibaba.fastjson.JSONArray resultArray = jsonObject.getJSONArray("result");
                JSONObject jsonObject1 = (JSONObject) resultArray.get(0);
                ObjectMapper objectMapper = new ObjectMapper();
                // 反序列化 JSON 字符串为 Java 对象
                CalcuOrderDaysResponse.Drug drug1 = objectMapper.readValue(JSON.toJSONString(jsonObject1), CalcuOrderDaysResponse.Drug.class);
                if(StringUtil.isBlank(drug1.getSingleDose())){
                    drug1.setSingleDose("1");
                }
                return drug1;
            } else {
                log.info("处方用药天数推荐调用失败");
            }
        } catch (Exception e) {
            log.error("处方用药天数推荐调用失败" + e.getMessage());
        }
        //调用左医
        CalcuOrderDaysResponse.Drug mergeCallsZy= mergeCallsZy(requestBody);
        if(mergeCallsZy != null){
            mergeCallsZy.setSource("左医");
            return mergeCallsZy;
        } else {
            log.info("获取左医数据失败");
            return new CalcuOrderDaysResponse.Drug();
        }
    }


    public static void main(String[] args) {
        /*JSONObject requestBody = new JSONObject();
        requestBody.put("app_id", "71D3E5C723EE22CF807266490FBB60D307E46F98A04D4FAE717F5E673E371B975A76830BC2187ED633CD5208E6CB08AF");
        requestBody.put("url", "https://tmedapi.ehealthnow.net/search/zy-replica");
        requestBody.put("gender", "女");
        requestBody.put("age", "27 岁");
        List<String> diagnosis = new ArrayList<>();
        diagnosis.add("身体浅表损伤");
        requestBody.put("diagnosis", diagnosis);
        requestBody.put("pres_num", 2);
        JSONArray drugList = new JSONArray();
        JSONObject drug = new JSONObject();
        drug.put("name", "积雪苷霜软膏");
        drug.put("size", "30g");
        drugList.put(drug);
        requestBody.put("drug_list", drugList);
        System.out.printf("2222222222222222222" +  mergeCalls(requestBody));*/

        JSONObject requestBody = new JSONObject();
        requestBody.put("app_id", "71D3E5C723EE22CF807266490FBB60D307E46F98A04D4FAE717F5E673E371B975A76830BC2187ED633CD5208E6CB08AF");
        requestBody.put("url", "https://tmedapi.ehealthnow.net/search/zy-replica");
        requestBody.put("gender", "男");
        requestBody.put("age", "28 岁");
        List<String> diagnosis = new ArrayList<>();
        diagnosis.add("小儿感冒");
        requestBody.put("diagnosis", diagnosis);
        requestBody.put("pres_num", 2);
        JSONArray drugList = new JSONArray();
        JSONObject drug = new JSONObject();
        drug.put("name", "藿香正气滴丸");
        drug.put("size", "2.6gx6袋");
        drugList.put(drug);
        requestBody.put("drug_list", drugList);
        System.out.printf("2222222222222222222" +  mergeCalls(requestBody));
    }
}
