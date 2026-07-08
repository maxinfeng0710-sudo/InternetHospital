package com.zeroy.huamei.hospital.prescription.dto;

import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author lty
 */
@Data
public class PrescriptionFileDTO<T> {

    /**
     * 处方ID
     */
    private Long id;
    /**
     * 处方开立日期
     */
    private Date openingDate;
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
    private String diagnostic;

    // 证型  中药
    private String syndromeType;

    private Date createTime;


    /**
     * 与本人关系
     */
    private String relationship;

    private List<T> items;

    private ZeroyDoctor doctor;

    private Familyfiles patient;

    private ZeroyOrganization organization;

    private QuoteInterrogation interrogation;

    private BigDecimal medicalPrice;

    public PrescriptionFileDTO(){}

    public PrescriptionFileDTO(Prescription prescription){
        this.id = prescription.getId();
        this.openingDate = prescription.getOpeningDate();
        this.examineDoctorId = prescription.getExamineDoctorId();
        this.reviewDoctorId = prescription.getReviewDoctorId();
        this.createTime = prescription.getCreateTime();
        this.medicalPrice = prescription.getTotalPrice();
    }

}
