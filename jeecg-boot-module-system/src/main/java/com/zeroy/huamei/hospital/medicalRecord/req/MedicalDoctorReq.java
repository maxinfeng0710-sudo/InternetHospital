package com.zeroy.huamei.hospital.medicalRecord.req;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author MXF
 * @date 2025/8/18
 */
@Data
public class MedicalDoctorReq {
    /**
     * 开始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    /**
     * 结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;


    /**
     * 处理量
     */
    private Integer processingCapacity;

    /**
     * 拒单量
     */
    private Integer refusalQuantity;

    /**
     * 超时量
     */
    private Integer timeoutAmount;

    /**
     * 有效量
     */
    private Integer effectiveDose;

    /**
     * 超时率
     */
    private String timeoutRate;
}
