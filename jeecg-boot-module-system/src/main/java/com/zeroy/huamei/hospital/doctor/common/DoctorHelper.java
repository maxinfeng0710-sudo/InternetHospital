package com.zeroy.huamei.hospital.doctor.common;

import com.zeroy.huamei.hospital.doctor.service.DoctorService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.RedisUtil;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * @author lty
 */
@Slf4j
@AllArgsConstructor
@Component
public class DoctorHelper {

    private static RedisUtil REDIS_UTIL;
    private final RedisUtil redisUtil;
    private static DoctorService DOCTOR_SERVICE;
    private final DoctorService doctorService;
    private static IZeroyUserinfoService USERINFO_SERVICE;
    private final IZeroyUserinfoService userinfoService;
    private static IZeroyOrganizationService ORGANIZATION_SERVICE;
    private final IZeroyOrganizationService organizationService;

    private static final String DOCTOR_NAME_PREFIX = "doctor:map:name:";
    private static final String DOCTOR_ORGANIZATION_PREFIX = "doctor:map:organization:";
    private static final Long EXPIRE_TIME = 60 * 60 * 24 * 7L;

    @PostConstruct
    public void init() {
        REDIS_UTIL = redisUtil;
        DOCTOR_SERVICE = doctorService;
        USERINFO_SERVICE = userinfoService;
        ORGANIZATION_SERVICE = organizationService;
    }

    public static String getDoctorNameById(Long doctorId) {
        if (doctorId == null) {
            return null;
        }
        Object name = REDIS_UTIL.get(DOCTOR_NAME_PREFIX + doctorId);
        if (name != null) {
            return name.toString();
        }
        ZeroyDoctor doctor = DOCTOR_SERVICE.getById(doctorId);
        if(doctor == null){
            return "未知";
        }
        REDIS_UTIL.set(DOCTOR_NAME_PREFIX + doctorId, doctor.getName(), EXPIRE_TIME);
        return doctor.getName();
    }

    public static String getOrganizationNameByDoctorId(Long doctorId) {
        if (doctorId == null) {
            return null;
        }
        Object organizationName = REDIS_UTIL.get(DOCTOR_ORGANIZATION_PREFIX + doctorId);
        if (organizationName != null) {
            return organizationName.toString();
        }
        ZeroyUserinfo userinfo = USERINFO_SERVICE.getUserInfoByDoctorId(doctorId);
        ZeroyOrganization organization = ORGANIZATION_SERVICE.getById(userinfo.getOrganizationId());
        REDIS_UTIL.set(DOCTOR_ORGANIZATION_PREFIX + doctorId, organization.getOrganizationName(), EXPIRE_TIME);
        return organization.getOrganizationName();
    }

}
