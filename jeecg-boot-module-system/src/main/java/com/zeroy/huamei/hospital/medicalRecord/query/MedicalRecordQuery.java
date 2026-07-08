package com.zeroy.huamei.hospital.medicalRecord.query;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class MedicalRecordQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    // 对应问诊ID
    @Excel(name = "对应问诊ID", width = 15)
    private String examineDoctor;

    // 问诊发起时间
    private Date faqiTime;

    // 问诊接诊时间
    private Date receiveTime;

    // 开具时间
    private Date bingliOverTime;

    // 患者
    private String patientName;

    // 医生
    private String doctorName;

    // Pdf
    private String caPdfFilePath;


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
     * 问诊状态
     */
    private String inquiryStatus;

    /**
     * 是否超时  默认0 接诊超时订单1 全流程超时订单2
     */
    private String isTimeout;

    /**
     * 数据类型
     */
    private String type;


}
