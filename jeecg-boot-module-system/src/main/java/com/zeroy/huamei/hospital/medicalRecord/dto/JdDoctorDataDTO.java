package com.zeroy.huamei.hospital.medicalRecord.dto;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * @author MXF
 * @date 2025/7/30
 */
@Data
public class JdDoctorDataDTO {
    /**
     * 项目成员
     */
    @Excel(name = "项目成员", width = 15)
    private String projectMembers;

    /**
     * 角色
     */
    @Excel(name = "角色", width = 15)
    private String role;

    /**
     * 标签
     */
    @Excel(name = "标签", width = 15)
    private String label;

    /**
     * 处理量
     */
    @Excel(name = "处理量", width = 15)
    private String processingCapacity;

    /**
     * 拒单量
     */
    @Excel(name = "拒单量", width = 15)
    private String refusalQuantity;

    /**
     * 超时量
     */
    @Excel(name = "超时量", width = 15)
    private String timeoutAmount;
    /**
     * 超时率
     */
    @Excel(name = "超时率", width = 15)
    private String timeoutRate;
    /**
     * 有效量
     */
    @Excel(name = "有效量", width = 15)
    private String effectiveDose;
}

