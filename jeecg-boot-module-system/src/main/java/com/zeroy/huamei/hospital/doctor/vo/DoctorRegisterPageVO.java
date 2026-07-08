package com.zeroy.huamei.hospital.doctor.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegisterFile;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class DoctorRegisterPageVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private Date createTime;

    private Integer state;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 医院
     */
    private String hospital;

    /**
     * 行政科室
     */
    private String department;

    private String organizationName;

    /**
     * 职称
     */
    private String title;

    /**
     * 身份证号
     */
    private String idCardNumber;

    /**
     * 姓名
     */
    private String name;

    /**
     * 头像
     */
    private DoctorRegisterFileVO avatar;

    private DoctorRegisterFileVO idCardBack;

    private DoctorRegisterFileVO idCardFront;

    private List<DoctorRegisterFileVO> professionalCertificate;

    private List<DoctorRegisterFileVO> qualificationCertificate;

    private List<DoctorRegisterFileVO> titleCertificate;

    private List<DoctorRegisterFileVO> signature;


    public void addProfessional(DoctorRegisterFile file) {
        if (file == null) {
            return;
        }
        if (this.professionalCertificate == null) {
            this.professionalCertificate = new ArrayList<>();
        }
        this.professionalCertificate.add(new DoctorRegisterFileVO(file));
    }

    public void addQualification(DoctorRegisterFile file) {
        if (file == null) {
            return;
        }
        if (this.qualificationCertificate == null) {
            this.qualificationCertificate = new ArrayList<>();
        }
        this.qualificationCertificate.add(new DoctorRegisterFileVO(file));
    }

    public void addTitleCertificate(DoctorRegisterFile file) {
        if (file == null) {
            return;
        }
        if (this.titleCertificate == null) {
            this.titleCertificate = new ArrayList<>();
        }
        this.titleCertificate.add(new DoctorRegisterFileVO(file));
    }

    public void addSignature(DoctorRegisterFile file) {
        if (file == null) {
            return;
        }
        if (this.signature == null) {
            this.signature = new ArrayList<>();
        }
        this.signature.add(new DoctorRegisterFileVO(file));
    }

}
