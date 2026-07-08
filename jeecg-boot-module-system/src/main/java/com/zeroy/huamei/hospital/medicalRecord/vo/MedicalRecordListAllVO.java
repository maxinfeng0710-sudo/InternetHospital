package com.zeroy.huamei.hospital.medicalRecord.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.util.Date;


@Data
public class MedicalRecordListAllVO {

    // 对应问诊ID
    @Excel(name = "对应问诊ID", width = 15)
    private String quoId;

    // 问诊发起时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "问诊发起时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    private Date faqiTime;

    // 问诊接诊时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "问诊接诊时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    private Date receiveTime;

    /**
     *接诊时间差
     */
    @Excel(name = "接诊时间差（秒）", width = 15)
    private String treatmentTimeDifference;

    // 开具时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "全流程完成时间", width = 15)
    private String bingliOverTime;


    /**
     * 全流程时间差
     */
    @Excel(name = "全流程时间差（秒）", width = 15)
    private String processTimeDifference;

    // 开具时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
//    @Excel(name = "医生开方时间", width = 15)
    private String openingDate;

//    医生处理时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "医生处理时间", width = 15)
    private String doctorProcessingTime;

    //    医生处理时间
    @Excel(name = "医生处理时间时间差（秒）", width = 15)
    private String doctorProcessingTimeDifference;




    // 患者
    @Excel(name = "患者", width = 15)
    private String patientName;

    // 医生
    @Excel(name = "医生", width = 15)
    private String doctorName;

    /**
     * 类型
     */
    @Excel(name = "类型", width = 15)
    private String type;


    /**
     * 初审人
     */
    @Excel(name = "初审人", width = 15)
    private String reviewer;
    /**
     * 初审时间
     */
    @Excel(name = "初审时间", width = 15)
    private String examineTime;

    //    初审时间差
    @Excel(name = "初审时间差（秒）", width = 15)
    private String examineDifference;
    /**
     * 复审人
     */
    @Excel(name = "复审人", width = 15)
    private String reexamine;
    /**
     * 复核时间
     */
    @Excel(name = "复审时间", width = 15)
    private String reviewTime;

    //    复审时间差
    @Excel(name = "复审时间差（秒）", width = 15)
    private String reviewDifference;



    /**
     * 问诊状态
     */
    @Excel(name = "状态", width = 15,dicCode = "jie_zhen_state")
    private String consultationState;

    // 拒绝原因
    @Excel(name = "问诊拒绝原因", width = 15)
    private String reasonRejection;

    // 拒绝原因
    @Excel(name = "处方拒绝原因", width = 15)
    private String remark;

    /**
     * 初审拒绝时间
     */
    private String preliminaryExaminationReasonTime;

    // Pdf
    private String caPdfFilePath;


    /**病例开具时间*/
    private String medicalRecordTime;
    /**
     * 修改时间
     */
    private String updateTime;

    /**
     * 处方capdf地址
     */
    private String prescriptionCaPdfFilePath;

    /**
     * 用户判断数据是非药还是药品
     */
    private String wpiId;

    /**
     * 医生拒绝时间
     */
    private String reasonTime;

    private String doctorId;

    private String userId;


}
