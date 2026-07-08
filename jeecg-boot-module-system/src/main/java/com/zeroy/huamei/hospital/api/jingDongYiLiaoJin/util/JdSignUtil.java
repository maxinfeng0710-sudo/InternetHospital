package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util;

import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.SplJdDataDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.*;

/**
 * 京东签名工具类
 *
 */
@Slf4j
public class JdSignUtil {

    /**
     * 签名
     * @param params 待签名的参数,注意此处TreeMap<String, Object> Object必须是基本类型！！！
     * @param saltValue 盐值（联系对接研发获取）
     * @return 签名结果
     */
    public static String sign(TreeMap<String, Object> params, String saltValue) {
        // 添加盐值
        params.put("salt", saltValue);
        // 将参数拼接成字符串（使用=连接key和value，&连接不同的键值对）
        StringBuilder sb = new StringBuilder();
        for (String key : params.keySet()) {
            sb.append(key).append("=").append(params.get(key)).append("&");
        }
        // 去掉最后一个&
        String paramStr = sb.toString().trim().substring(0, sb.length() - 1);

        // 使用Sha256生成摘要
        String sign = DigestUtil.sha256Hex(paramStr);
        //log.info("JdSignUtil -> sign end, sign={}", sign);
        // 移除盐值
        params.remove("salt");
        return sign;
    }

    /**
     * 验签
     *
     * @param jsonParam 接口请求的JSON参数对象
     * @param saltValue 盐值（联系对接研发获取）
     * @return 如果请求签名与校验签名一致，则返回true；否则返回false
     */
    public static Boolean checkSign(JSONObject jsonParam, String saltValue) {
        String requestSign = jsonParam.getString("sign");
        Map<String, Object> mapParam = jsonParam.getInnerMap();
        mapParam.remove("sign");
        mapParam.put("data", JSON.toJSONString(jsonParam.get("data"), SerializerFeature.MapSortField));
        String checkSign = sign(new TreeMap<>(mapParam), saltValue);
        return Objects.equals(requestSign, checkSign);
    }


    public static void main(String[] args) throws Exception {
        // 构建业务数据 data
        JSONObject data = new JSONObject();
        data.put("userId", "3x299302794720_0");

        // 患者信息（加密处理）
        JSONObject patientInfo = new JSONObject();
        patientInfo.put("patientName", AesUtil.encrypt("陈忆晨", "3fc8ba7d9edd3b1ad586413339898b26", "fe41f8cc647d5d54"));
        patientInfo.put("idCardType", 1);
        patientInfo.put("idCardNo", AesUtil.encrypt("441225199508150029", "3fc8ba7d9edd3b1ad586413339898b26", "fe41f8cc647d5d54"));
        patientInfo.put("sex", 2); // 女
        data.put("patientInfo", patientInfo);

        // 监护人信息（为空）
        JSONObject guardianInfo = new JSONObject();
        guardianInfo.put("guardianName", null);
        guardianInfo.put("idCardType", null);
        guardianInfo.put("idCardNo", null);
        guardianInfo.put("sex", null);
        data.put("guardianInfo", guardianInfo);

        // 主诉
        data.put("chiefComplaint", "体质虚寒;");

        // SKU 列表
        JSONObject skuItem = new JSONObject();
        skuItem.put("authorizedNo", null);
        skuItem.put("diseaseName", "畏寒疲劳，身体沉重");
        skuItem.put("genericName", null);
        skuItem.put("healthAdvice", "建议中医辩证治疗");
        skuItem.put("manufacturer", null);
        skuItem.put("skuId", 100094265188L);
        skuItem.put("skuName", "艾灸服务");
        skuItem.put("skuNum", "1");
        skuItem.put("skuType", 3);
        skuItem.put("spec", null);
        skuItem.put("unit", null);
        List<JSONObject> skuList = new ArrayList<>();
        skuList.add(skuItem);
        data.put("skuList", skuList);
        data.put("buyUrl", null);

        // 构建请求参数 TreeMap
        TreeMap<String, Object> treeMap = new TreeMap<>();
        treeMap.put("channelNo", "13156163911450625"); // 你原数据是null，可以设置一个或留空
        treeMap.put("data", JSON.toJSONString(data, SerializerFeature.MapSortField));
        treeMap.put("requestId", UUID.randomUUID().toString());
        treeMap.put("timeStamp", System.currentTimeMillis());

        // 生成签名
        String sign = JdSignUtil.sign(treeMap, "564bcd66ffe9720134d7dfc753bc130c");
        treeMap.put("sign", sign);

        // 替换回原始的 data（用于发送）
        treeMap.put("data", data);

        // 打印参数
        System.out.println("请求参数: " + JSON.toJSONString(treeMap));

        // 签名验证（可选）
        JSONObject jsonParam = JSON.parseObject(JSON.toJSONString(treeMap));
        boolean valid = JdSignUtil.checkSign(jsonParam, "564bcd66ffe9720134d7dfc753bc130c");
        System.out.println(valid ? "签名验证通过" : "签名验证失败");
    }







    /**
     * 验签示例
     * 注意用JSONObject或者Map反序列化验签！！！
     * 注意用JSONObject或者Map反序列化验签！！！
     * 注意用JSONObject或者Map反序列化验签！！！
     */
/*    public static void main(String[] args) {
        //模拟接收到的请求参数json字符串
        String jsonStr = "{\"channelNo\":\"13156163911450625\"," +
                "\"data\":{\"a\":\"1\",\"b\":\"2\"},\"requestId\":\"166ca91c-c32f-43a8-9fc7-96a73a52e065\",\"salt\":\"470bbfb1f898ae50990ff74453d49920\",\"sign\":\"cba9a5cad93ceddbd801fbc925886c4e7ac766aba680e61a140bd126648bb99c\",\"timeStamp\":1736245373951}";
        //将json字符串转换为JSONObject对象,这里注意用JSONObject或者Map反序列化验签！！！
        //京东不定期会增加接口参数，避免因为增加参数导致验签失败！！！
        JSONObject jsonParam = JSON.parseObject(jsonStr);
        //校验签名 saltValue 盐值（联系对接研发获取）
        Boolean flag = JdSignUtil.checkSign(jsonParam, "470bbfb1f898ae50990ff74453d49920");
        System.out.println(flag);
    }*/
}
