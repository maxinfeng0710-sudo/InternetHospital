package com.zeroy.huamei.common;

import lombok.extern.slf4j.Slf4j;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class AddressUtil {

    //private static final String TENCENT_MAP_KEY = "E6YBZ-GBOWL-NFRPR-MWB6E-BQE67-CXBKI";
    /**
     * 地球半径,单位 m
     */
    private static final double EARTH_RADIUS = 6378137;

    public static String province(String address) {
        if (address.startsWith("北京市") || address.startsWith("天津市") || address.startsWith("上海市") || address.startsWith("重庆市")) {
            address = address.substring(0, 3) + "市辖区" + address.substring(3);
        }
        if (address.startsWith("香港特别行政区") || address.startsWith("澳门特别行政区")) {
            address = address.substring(0, 7) + "市辖区" + address.substring(7);
        }
        String regex = "(?<province>[^省]+自治区|.*?省|.*?行政区|.*?市)(?<city>[^市]+自治州|.*?地区|.*?行政单位|.+盟|市辖区|.*?市|.*?县)(?<county>[^县]+县|.+区|.+市|.+旗|.+海域|.+岛)?(?<town>[^区]+区|.+镇)?(?<village>.*)";
        Matcher m = Pattern.compile(regex).matcher(address);
        String province = null;
        while (m.find()) {
            province = m.group("province");
        }
        return province;
    }

    public static String city(String address) {
        if (address.startsWith("北京市") || address.startsWith("天津市") || address.startsWith("上海市") || address.startsWith("重庆市")) {
            address = address.substring(0, 3) + "市辖区" + address.substring(3);
        }
        if (address.startsWith("香港特别行政区") || address.startsWith("澳门特别行政区")) {
            address = address.substring(0, 7) + "市辖区" + address.substring(7);
        }
        String regex = "(?<province>[^省]+自治区|.*?省|.*?行政区|.*?市)(?<city>[^市]+自治州|.*?地区|.*?行政单位|.+盟|市辖区|.*?市|.*?县)(?<county>[^县]+县|.+区|.+市|.+旗|.+海域|.+岛)?(?<town>[^区]+区|.+镇)?(?<village>.*)";
        Matcher m = Pattern.compile(regex).matcher(address);
        String province;
        String city = null;
        while (m.find()) {
            province = m.group("province");
            if (province.equals("北京市") || province.equals("天津市") || province.equals("上海市") || province.equals("重庆市")) {
                city = province;
            } else {
                city = m.group("city");
            }
        }
        return city;
    }

    public static int getDistance(String longitude1, String latitude1, String longitude2, String latitude2) {
        // 纬度
        double lat1 = Math.toRadians(Double.parseDouble(latitude1));
        double lat2 = Math.toRadians(Double.parseDouble(latitude2));
        // 经度
        double lng1 = Math.toRadians(Double.parseDouble(longitude1));
        double lng2 = Math.toRadians(Double.parseDouble(longitude2));
        // 纬度之差
        double a = lat1 - lat2;
        // 经度之差
        double b = lng1 - lng2;
        // 计算两点距离的公式
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) +
                Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(b / 2), 2)));
        s =  s * EARTH_RADIUS;
        return (int) s;
    }
}
