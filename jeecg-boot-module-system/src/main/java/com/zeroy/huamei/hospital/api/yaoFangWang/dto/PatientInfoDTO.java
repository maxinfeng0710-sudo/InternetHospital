package com.zeroy.huamei.hospital.api.yaoFangWang.dto;

import lombok.Data;

/**
 * 用药人信息子实体
 */
@Data
public class PatientInfoDTO {
    /**
     * 用药人名称
     */
    private String patient_name;
    /**
     * 用药人证件类型
     */
    private String patientid_no_type;
    /**
     * 用药人证件号
     */
    private String patientid_no;
    /**
     * 用药人电话
     */
    private String patient_mobile;
    /**
     * 性别:1男 0女
     */
    private String patient_sex;
    /**
     * 年龄
     */
    private String patient_age;
    /**
     * 体重 如果没有,可以传0
     */
    private String patient_weight;
    /**
     * 家族病史:0=无 1=有
     */
    private String fmh_type;
    /**
     * 过往病史:0=无 1=有
     */
    private String pmh_type;
    /**
     * 过敏史:0=无 1=有
     */
    private String amh_type;
    /**
     * 家族病史具体描述(当fmh_type=1时)
     */
    private String fmh;
    /**
     * 过往病史具体描述(当pmh_type=1时)
     */
    private String pmh;
    /**
     * 过敏史具体描述(当amh_type=1时)
     */
    private String amh;
    /**
     * 是否妊娠哺乳:0=无 1=有
     */
    private String nurse_type;
}
