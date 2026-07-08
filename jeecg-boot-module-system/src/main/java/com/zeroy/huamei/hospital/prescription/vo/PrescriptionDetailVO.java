package com.zeroy.huamei.hospital.prescription.vo;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.doctor.dto.ChinesePrescriptionDTO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import lombok.Data;
import org.jeecg.common.util.encryption.AesEncryptUtil;

import java.util.Date;
import java.util.List;

/**
 * @author lty
 */
@Data
public class PrescriptionDetailVO {

    // 就诊人姓名
    private String patientName;
    // 就诊人证件号
    private String patientSex;
    private Integer patientAge;
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    private Date patientBirthday;
    private String patientWeight;
    // 疾病
    private String disease;
    // 诊断结果
    private String diagnosis;
    // 证型  中药
    private String syndromeType;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    // 就诊日期
    private Date interrogationDate;

    // 就诊科室
    private String organizationName;
    // 医生
    private String doctorName;
    // 处方笺pdf路径
    private String pdfPath;
    // 病历pdf路径
    private String medicalRecordPath;
    // 所有药品
    private List<WesternPrescriptionItemVO> items;

    private ChinesePrescriptionDTO instruction;

    public void setPatient(Familyfiles familyfiles) {
        this.patientName = familyfiles.getName();
        if (familyfiles.getSex() != null) {
            this.patientSex = familyfiles.getSex() == 1 ? "男" : "女";
        } else if (familyfiles.getIdCard() != null
                && IdcardUtil.isValidCard(AesEncryptUtil.desEncrypt(familyfiles.getIdCard()))) {
            this.patientSex = IdcardUtil.getGenderByIdCard(AesEncryptUtil.desEncrypt(familyfiles.getIdCard())) == 1 ? "男" : "女";
        }
        if (familyfiles.getBirthday() != null) {
            this.patientAge = DateUtil.ageOfNow(familyfiles.getBirthday());
            this.patientBirthday = familyfiles.getBirthday();
        } else if (familyfiles.getIdCard() != null
                && IdcardUtil.isValidCard(AesEncryptUtil.desEncrypt(familyfiles.getIdCard()))) {
            this.patientAge = IdcardUtil.getAgeByIdCard(AesEncryptUtil.desEncrypt(familyfiles.getIdCard()));
            this.patientBirthday = IdcardUtil.getBirthDate(AesEncryptUtil.desEncrypt(familyfiles.getIdCard()));
        }
        this.patientWeight = familyfiles.getWeight();
    }
}
