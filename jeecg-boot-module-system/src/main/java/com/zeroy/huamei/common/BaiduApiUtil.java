package com.zeroy.huamei.common;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.util.UriUtils;


@Slf4j
public class BaiduApiUtil {

    private static String AK = "";

    private static String URL = "https://api.map.baidu.com/geoconv/v1/?";

    /**
     * 火星坐标（gcj02），即高德地图、腾讯地图和MapABC等地图使用的坐标转化成百度坐标
     *
     * @param lng 经度
     * @param lat 纬度
     */
    // 文档位置：https://lbsyun.baidu.com/faq/api?title=webapi/guide/changeposition-base
    public static Address convert(String lng, String lat) throws Exception {
        JSONObject param = new JSONObject();
        param.put("coords", lng + "," + lat);
        param.put("from", 3);
        param.put("to", 5);
        param.put("ak", AK);

        StringBuilder queryString = new StringBuilder();
        queryString.append(URL);

        for (String key : param.keySet()) {
            queryString
                    .append(key)
                    .append("=")
                    .append(UriUtils.encode(param.getString(key), "UTF-8"))
                    .append("&");
        }

        if (queryString.length() > 0) {
            queryString.deleteCharAt(queryString.length() - 1);
        }

        String resp = HttpUtil.get(queryString.toString());

        if (StrUtil.isBlank(resp) || !(JSON.parse(resp) instanceof JSONObject)) {
            log.error("百度坐标转换接口调用失败，{}", resp);
            throw new Exception("百度坐标转换接口调用失败，" + resp);
        }
        JSONObject res = JSONObject.parseObject(resp);
        if (res.getIntValue("status") != 0) {
            log.error("百度坐标转换接口调用失败，{}", res.toJSONString());
            throw new Exception("百度坐标转换接口调用失败，" + res.toJSONString());
        }

        log.info("百度坐标转换接口调用成功，{}", res.toJSONString());

        return JSONObject.parseObject(res.getJSONArray("result").getJSONObject(0).toJSONString(), Address.class);
    }

    public static class Address{
        public String x;
        public String y;
    }


    private static final double X_PI = Math.PI * 3000.0 / 180.0;

    /**
     * GCJ02 转 BD09（百度坐标）
     * @param lat 纬度
     * @param lng 经度
     * @return [bdLat, bdLng]
     */
    public static double[] gcj02ToBd09(double lat, double lng) {
        double z = Math.sqrt(lng * lng + lat * lat) + 0.00002 * Math.sin(lat * X_PI);
        double theta = Math.atan2(lat, lng) + 0.000003 * Math.cos(lng * X_PI);
        double bdLng = z * Math.cos(theta) + 0.0065;
        double bdLat = z * Math.sin(theta) + 0.006;
        return new double[]{bdLat, bdLng};
    }

    public static void main(String[] args) {
        System.out.printf("" + regeo("39.924134","116.455572"));
    }
    /**
     * 逆地理编码（坐标转地址）
     * 传入：GCJ02 坐标
     * 返回：地址信息 + 转换后的 BD09 坐标
     */
    public static BaiduAddressVO regeo(String lat, String lng) {
        // 接口地址
        String url = "https://api.map.baidu.com/reverse_geocoding/v3/";

        // 拼接参数
        String params = "?ak=" + AK
                + "&output=json"
                + "&coordtype=gcj02ll"     // 你传入的是 GCJ02
                + "&ret_coordtype=gcj02ll" // 接口返回仍是 GCJ02
                + "&extensions_poi=1"
                + "&location=" + lat + "," + lng;

        // 请求
        String resp = HttpUtil.get(url + params);
        JSONObject json = JSONObject.parseObject(resp);

        if (json.getIntValue("status") != 0) {
            throw new RuntimeException("百度逆地理接口异常：" + json.getString("msg"));
        }

        JSONObject result = json.getJSONObject("result");
        JSONObject location = result.getJSONObject("location");

        // 接口返回的是 GCJ02
        double gcjLat = location.getDoubleValue("lat");
        double gcjLng = location.getDoubleValue("lng");

        // ========== 核心：转成 BD09 ==========
        double[] bd09 = gcj02ToBd09(gcjLat, gcjLng);
        double bdLat = bd09[0];
        double bdLng = bd09[1];

        // 封装返回
        BaiduAddressVO vo = new BaiduAddressVO();
        vo.setLat(bdLat);
        vo.setLng(bdLng);
        vo.setAddress(result.getString("formatted_address"));
        vo.setPoiAddress(result.getString("formatted_address_poi"));
        vo.setAdcode(result.getJSONObject("addressComponent").getString("adcode"));
        return vo;
    }

    @Data
    public static class BaiduAddressVO {
        private Double lat;      // BD09纬度
        private Double lng;      // BD09经度
        private String address;  // 地址
        private String poiAddress;
        private String adcode;
    }
}
