package com.zeroy.huamei.hospital.thirdParty.yifeng.util;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DistanceUtil {

    private static final double R = 6371; // 地球半径，单位：公里

    // 将角度转化为弧度
    public static double toRadians(double degree) {
        return degree * (Math.PI / 180);
    }

    // 计算两点之间的距离（单位：公里）
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double lat1Rad = toRadians(lat1);
        double lon1Rad = toRadians(lon1);
        double lat2Rad = toRadians(lat2);
        double lon2Rad = toRadians(lon2);
        double dLat = lat2Rad - lat1Rad;
        double dLon = lon2Rad - lon1Rad;
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c; // 返回距离，单位：公里
    }

    // 判断两点是否相隔3公里
    public static boolean isWithin3km(double lon1, double lat1, double lon2, double lat2) {
        double distance = calculateDistance(lat1, lon1, lat2, lon2);
        log.info("距离门店：{}",distance);
        return distance <= 5; // 如果距离小于或等于5公里，返回true
    }
}
