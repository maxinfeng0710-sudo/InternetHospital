package com.zeroy.huamei.hospital.prescription.dto;

import lombok.Data;

import java.util.List;

/**
 * @author lty
 */
@Data
public class PrescriptionDTO {

    /**
     * 处方ID
     */
    private Long id;
    /**
     * 处方开立日期
     */
    private String openingDate;
    /**
     * 处方开立医师ID
     */
    private Long openDoctorId;
    /**
     * 处方审核药剂师ID
     */
    private Long examineDoctorId;
    /**
     * 第二位处方审核药剂师ID
     */
    private Long reviewDoctorId;
    /**
     * 诊断编码
     */
    private String diagnosticCode;
    /**
     * 问诊编号
     */
    private String outpatientNo;
    /**
     * 用户ID
     */
    private Long personId;
    /**
     * 就诊人姓名
     */
    private String patientName;
    /**
     * 电话
     */
    private String telephone;
    /**
     * 证件号
     */
    private String idCard;
    /**
     * 与本人关系
     */
    private String relationship;
    /**
     * 机构名
     */
    private String organizationName;

    List<WesternPrescriptionItemDTO> items;

}
