package com.zeroy.huamei.hospital.doctor.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegister;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegisterFile;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
@TableName("doctor_register")
@EqualsAndHashCode(callSuper = false)
public class DoctorRegisterVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 微信open_id
     */
    private String openId;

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

    /**
     * 职称
     */
    private String title;

    /**
     * 专业方向——对应后台维护的科室ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long organizationId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 身份证号
     */
    private String idCardNumber;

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

    public DoctorRegisterVO() {
    }

    public DoctorRegisterVO(DoctorRegister doctorRegister) {
        this.id = doctorRegister.getId();
        this.openId = doctorRegister.getOpenId();
        this.phone = doctorRegister.getPhone();
        this.hospital = doctorRegister.getHospital();
        this.department = doctorRegister.getDepartment();
        this.title = doctorRegister.getTitle();
        this.organizationId = doctorRegister.getOrganizationId();
        this.name = doctorRegister.getName();
        this.idCardNumber = doctorRegister.getIdCardNumber();
    }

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
