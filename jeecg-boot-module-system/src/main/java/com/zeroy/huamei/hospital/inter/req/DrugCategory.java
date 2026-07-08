package com.zeroy.huamei.hospital.inter.req;

import lombok.Data;

import java.util.Date;

@Data
public class DrugCategory {
    /**
     * 单位ID
     */
    private String unitID;

    /**
     * 机构ID
     */
    private String organID;

    /**
     * 机构名称
     */
    private String organName;

    /**
     * 药品分类（自定义编号）
     */
    private String drugClass;

    /**
     * 平台药品编码
     */
    private String platDrugCode;

    /**
     * 平台药品名称
     */
    private String platDrugName;

    /**
     * 医院药品编码
     */
    private String hospDrugCode;

    /**
     * 医院药品名称
     */
    private String hospDrugName;

    /**
     * 医院药品规格
     */
    private String hospDrugPacking;

    /**
     * 医院药品生产厂家/地区
     */
    private String hospDrugManuf;

    /**
     * 使用状态（启用/禁用）
     */
    private String useFlag;

    /**
     * 批准文号
     */
    private String approvalNumber;

    /**
     * 更新时间
     */
    private Date UploadTime;
}
