package com.zeroy.huamei.hospital.medicalRecord.vo;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * @author MXF
 * @date 2025/8/11
 */
@Data
public class MedicalRecordDoctorVO {
    /**
     * 医生id
     */

    private String doctorId;

    /**
     * 医生姓名
     */
    @Excel(name = "项目成员", width = 15)
    private String doctorName;

    /**
     * 标签
     */
    @Excel(name = "标签", width = 15)
    private String label;

    /**
     * 医生角色
     */
    @Excel(name = "角色", width = 15,dicCode = "userinfo_type")
    private String userType;
    /**
     * 医生类型
     */
    private String allRoles;

    /**
     * 处理量
     */
    @Excel(name = "处理量", width = 15)
    private Integer processingCapacity;

    /**
     * 拒单量
     */
    @Excel(name = "拒单量", width = 15)
    private Integer refusalQuantity;

    /**
     * 超时量
     */
    @Excel(name = "超时量", width = 15)
    private Integer timeoutAmount;

    /**
     * 有效量
     */
    @Excel(name = "有效量", width = 15)
    private Integer effectiveDose;

    /**
     * 超时率
     */
    @Excel(name = "超时率", width = 15)
    private String timeoutRate;


}
