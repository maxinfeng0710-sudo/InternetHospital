package com.zeroy.huamei.hospital.prescription.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.common.ConstantUtil;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.util.Date;

/**
 * @author lty
 * 后台管理平台——所有处方页面使用
 */
@Data
public class PrescriptionListAllVO {

    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "处方号", width = 15)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long quoId;

    // 患者姓名
    @Excel(name = "患者姓名", width = 15)
    private String patientName;

    // 医生ID
    @JsonIgnore
    private Long doctorId;

    // 开方医生
    @Excel(name = "开方医生", width = 15)
    private String openingDoctor;

    // 开方科室
    @Excel(name = "开方科室", width = 15)
    private String departmentName;

    // 开药时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "开药时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    private Date openingDate;

    // 初审药师ID
    @JsonIgnore
    private Long examineDoctorId;

    // 初审药师
    @Excel(name = "初审人", width = 15)
    private String examineDoctor;

    // 初审时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "初审时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    private Date examineTime;

    // 复审药师ID
    @JsonIgnore
    private Long reviewDoctorId;

    // 复审药师
    @Excel(name = "复审人", width = 15)
    private String reviewDoctor;

    // 复审时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "复审时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    private Date reviewTime;

    @Excel(name = "处方状态", width = 20, dicCode = "logistics_status")
    private Integer status;

    // 药品来源
    @Excel(name = "处方来源", width = 20, dicCode = "codex_source")
    private Integer medicalSource;

    @JsonIgnore
    private Integer orderStatus;

    @JsonIgnore
    private Integer prescriptionStatus;

    @JsonIgnore
    private Integer expressStatus;

    private Integer hcStatus;
    /**
     * 处方文件保存到监管平台的id
     */
    private String pdfFileHcId;
    /**
     * 病历文件保存到监管平台的id
     */
    private String medicalFileHcId;

    // 处方类型：1-西药；3-草药
    private Integer recipeType;

    // 问诊发起时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "问诊发起时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    private Date faqiTime;

    // 问诊接诊时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "问诊接诊时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    private Date receiveTime;

    @Excel(name = "渠道", width = 15, dicCode = "channel")
    private String source;

    @Excel(name = "拒绝原因", width = 15)
    private String remark;


    // 1-待支付；2-配货中；3-配送中；8-已完成；9-已过期；11-待初审；12-待复审；13-已拒绝；14-医生未提交
    public Integer getStatus(){
        if (prescriptionStatus == ConstantUtil.PRESCRIPTION_STATUS_WAIT) {
            return 14;
        }
        if (prescriptionStatus == ConstantUtil.PRESCRIPTION_STATUS_SUBMIT) {
            return 11;
        }
        if (prescriptionStatus == ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK) {
            return 12;
        }
        if (prescriptionStatus == ConstantUtil.PRESCRIPTION_STATUS_REFUSE) {
            return 13;
        }
        if (prescriptionStatus == ConstantUtil.PRESCRIPTION_STATUS_EXPIRED) {
            return 9;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID) {
            return 1;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressStatus == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING) {
            return 2;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressStatus == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING) {
            return 3;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressStatus == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST) {
            return 8;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND) {
            return 10;
        }
        return -1;
    }

}
