package com.zeroy.huamei.hospital.rpc.prescriptionCenter.dto;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.zeroy.huamei.hospital.api.prescriptionCenter.util.PrescriptionCenterConstant;
import com.zeroy.huamei.hospital.api.prescriptionCenter.util.SignUtil;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import com.zeroy.huamei.hospital.rpc.prescriptionCenter.dto.prescription.PrescriptionCenterDiagnoseDTO;
import com.zeroy.huamei.hospital.rpc.prescriptionCenter.dto.prescription.PrescriptionCenterPrescriptionDTO;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import lombok.Data;
import org.jeecg.common.util.encryption.AesEncryptUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class PrescriptionCenterUploadDTO {
    @JSONField(name = "Sign")
    private String Sign;
    // 医院编码
    @JSONField(name = "OrgCode")
    private String OrgCode;
    // 商⼾编码
    @JSONField(name = "MerchantCode")
    private String MerchantCode;
    // 科室编码
    @JSONField(name = "DeptCode")
    private String DeptCode;
    // 科室名称
    @JSONField(name = "DeptName")
    private String DeptName;
    // 医⽣代码
    @JSONField(name = "DoctCode")
    private String DoctCode;
    // 医⽣名称
    @JSONField(name = "DoctName")
    private String DoctName;
    // 医⽣电话
    @JSONField(name = "DoctPhone")
    private String DoctPhone;
    // 医⽣级别代码 1-住院医师；2-主治医师；3-副主任医师；4-主任医师
    @JSONField(name = "DoctLevel")
    private String DoctLevel;
    // 处⽅类型 0-普通处方；1-儿科处方；2-急诊处方；3-精⼀及⿇醉药品处⽅；4-精⼆处⽅
    @JSONField(name = "PresType")
    private Integer PresType;
    // 医保类型 30-自费
    @JSONField(name = "FeeType")
    private String FeeType;
    // 医保待遇，空字符串
    @JSONField(name = "InsuranceTreatment")
    private String InsuranceTreatment;
    // 1-西药；3-中药
    @JSONField(name = "CnWestType")
    private String CnWestType;
    // 证型
    @JSONField(name = "Symptoms")
    private String Symptoms;
    // 就诊号
    @JSONField(name = "TreatCode")
    private String TreatCode;
    // ⻔诊号
    @JSONField(name = "MZCode")
    private String MZCode;
    // 病人姓名
    @JSONField(name = "PatientName")
    private String PatientName;
    // 病人性别 0-未知；1-男；2-女
    @JSONField(name = "PatientSex")
    private String PatientSex;
    // 病人编号
    @JSONField(name = "PatientId")
    private String PatientId;
    // 手机号
    @JSONField(name = "Telephone")
    private String Telephone;
    // 出生日期
    @JSONField(name = "Birth")
    private String Birth;
    // 出身天数
    @JSONField(name = "Age")
    private String Age;
    // 身高，空字符串
    @JSONField(name = "Height")
    private String Height;
    // 体重，空字符串
    @JSONField(name = "Weight")
    private String Weight;
    // 体表⾯积，空字符串
    @JSONField(name = "BodySurface")
    private String BodySurface;
    // 身份证号
    @JSONField(name = "IdCard")
    private String IdCard;
    // 代办人姓名，空字符串
    @JSONField(name = "AgentName")
    private String AgentName;
    // 代办人身份证号，空字符串
    @JSONField(name = "AgentIdCard")
    private String AgentIdCard;
    // 医保卡号，空字符串
    @JSONField(name = "CardCode")
    private String CardCode;
    // 健康卡号，空字符串
    @JSONField(name = "HealthCode")
    private String HealthCode;
    // 处⽅总费⽤，单位：元，传0.0
    @JSONField(name = "TotalPrice")
    private Double TotalPrice;

    @JSONField(name = "Diagnose")
    private List<PrescriptionCenterDiagnoseDTO> Diagnose;

    @JSONField(name = "Prescription")
    private PrescriptionCenterPrescriptionDTO Prescription;

    public PrescriptionCenterUploadDTO(){}

    public PrescriptionCenterUploadDTO(com.zeroy.huamei.hospital.prescription.entity.Prescription p,
                                       ZeroyUserinfo userinfo,
                                       MedicalRecord medicalRecord,
                                       ZeroyOrganization organization,
                                       Familyfiles patient,
                                       List<WesternPrescriptionItemVO> items){
        this.OrgCode = PrescriptionCenterConstant.ORG_CODE;
        this.MerchantCode = PrescriptionCenterConstant.MERCHANT_CODE;
        this.DeptCode = organization.getId().toString();
        this.DeptName = organization.getOrganizationName();
        this.DoctCode = userinfo.getId().toString();
        this.DoctName = userinfo.getUserName();
        this.DoctPhone = userinfo.getTelephoneDesEncrypt();
        this.DoctLevel = "";
        this.PresType = 0;
        this.FeeType = "30";
        this.InsuranceTreatment = "";
        this.CnWestType = "1";
        this.Symptoms = "";
        this.TreatCode = p.getInterrogationId().toString();
        this.MZCode = medicalRecord.getOutpatientNo();
        this.PatientName = patient.getName();
        String patientIdCard = AesEncryptUtil.desEncrypt(patient.getIdCard());
        this.PatientSex = IdcardUtil.getGenderByIdCard(patientIdCard) == 1 ? "1" : "2";
        this.PatientId = patient.getId().toString();
        this.Telephone = AesEncryptUtil.desEncrypt(patient.getTelephone());
        this.Birth = DateUtil.formatDate(IdcardUtil.getBirthDate(patientIdCard));
        this.Age = DateUtil.between(IdcardUtil.getBirthDate(patientIdCard), new Date(), DateUnit.DAY) + "";
        this.Height = "";
        this.Weight = "";
        this.BodySurface = "";
        this.IdCard = patientIdCard;
        this.AgentName = "";
        this.AgentIdCard = "";
        this.CardCode = "";
        this.HealthCode = "";
        this.TotalPrice = p.getTotalPrice().doubleValue();
        PrescriptionCenterDiagnoseDTO diagnoseDTO = new PrescriptionCenterDiagnoseDTO(medicalRecord);
        this.Diagnose = new ArrayList<>();
        this.Diagnose.add(diagnoseDTO);
        this.Prescription = new PrescriptionCenterPrescriptionDTO(p, items);

        StringBuilder signParam = new StringBuilder();
        signParam.append("OrgCode").append("=").append(this.OrgCode).append("&");
        signParam.append("DeptCode").append("=").append(this.DeptCode).append("&");
        signParam.append("DoctCode").append("=").append(this.DoctCode).append("&");
        signParam.append("PresType").append("=").append(this.PresType).append("&");
        signParam.append("TreatCode").append("=").append(this.TreatCode).append("&");
        signParam.append("MZCode").append("=").append(this.MZCode).append("&");
        signParam.append("PatientName").append("=").append(this.PatientName).append("&");
        signParam.append("Age").append("=").append(this.Age);
        signParam.append(PrescriptionCenterConstant.APP_KEY);
        this.Sign = SignUtil.generateSign(signParam);
    }

    public static void main(String[] args) {

        JSONObject signParam = new JSONObject();
        signParam.put("RequestId", "11");
        signParam.put("OrgCode", "22");
        signParam.put("DeptCode", "33");
        for (String s : signParam.keySet()) {
            System.out.println(s);
        }

    }


}
