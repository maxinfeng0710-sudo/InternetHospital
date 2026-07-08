package com.zeroy.huamei.hospital.rpc.jiuzt.query;

import cn.hutool.core.util.IdcardUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.doctor.common.DoctorHelper;
import com.zeroy.huamei.hospital.prescription.dto.PrescriptionDTO;
import com.zeroy.huamei.hospital.prescription.dto.WesternPrescriptionItemDTO;
import lombok.Data;
import org.jeecg.common.util.encryption.AesEncryptUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 处方查询参数
 *
 * @author lty
 */
@Data
public class PrescriptionQuery {

    /**
     * 是否需要保存用药人信息(0=不保存；1=保存)
     */
    private String isSavePatientType;
    /**
     * 药品信息（注：非不传参数，但尽量信息传全）
     */
    private List<DrugQuery> prescriptionDrugsList;
    /**
     * 三方处方号
     */
    private String prescriptionNo;
    /**
     * 三方处方签URL
     */
    private String prescriptionImageUrl;
    /**
     * 是否需要实时转存处方图片: (1=是 ; 其他值=否)  传1
     */
    private String convertPrescriptionImageUrl;
    /**
     * 用药人信息：参数isSavePatientType为1时必传
     */
    private PatientQuery savePatientInfoRequest;
    /**
     * 开方日期（三方开具处方的时间：yyyy-MM-dd hh:mm:ss）
     */
    private String prescriptionTime;
    /**
     * 患者姓名（尽量传：保存处方签信息后需要在处方签页面显示的信息）
     */
    private String patientName;
    /**
     * 患者性别：M=男, F= 女（尽量传：保存处方签信息后需要在处方签页面显示的信息）
     */
    private String patientGender;
    /**
     * 患者年龄（尽量传：保存处方签信息后需要在处方签页面显示的信息）
     */
    private Integer age;
    /**
     * 开药医师姓名（尽量传：保存处方签信息后需要在处方签页面显示的信息）
     */
    private String doctorName;
    /**
     * 审方药师姓名（尽量传：保存处方签信息后需要在处方签页面显示的信息）
     */
    private String pharmacistName;
    /**
     * 配药药师姓名（尽量传：保存处方签信息后需要在处方签页面显示的信息）
     */
    @JSONField(name="dispensemeDicineName")
    private String dispenseMedicineName;
    /**
     * 核对药师姓名（尽量传：保存处方签信息后需要在处方签页面显示的信息）
     */
    private String checkPharmacistName;
    /**
     * 发药药师姓名（尽量传：保存处方签信息后需要在处方签页面显示的信息）
     */
    private String dispensingPharmacistName;

    /**
     * 诊断
     */
    private JSONArray prescriptionDiagnsList;

    public PrescriptionQuery() {
    }

    public PrescriptionQuery(PrescriptionDTO dto) {
        this.isSavePatientType = PrescriptionQuery.SAVE_PATIENT_TYPE_SAVE;
        this.convertPrescriptionImageUrl = "1";
        this.prescriptionTime = dto.getOpeningDate();
        this.patientName = dto.getPatientName();

        String idCard = AesEncryptUtil.desEncrypt(dto.getIdCard());

        if(1 == IdcardUtil.getGenderByIdCard(idCard)){
            this.patientGender = PrescriptionQuery.PATIENT_GENDER_MALE;
        }else {
            this.patientGender = PrescriptionQuery.PATIENT_GENDER_FEMALE;
        }
        this.age = IdcardUtil.getAgeByIdCard(idCard);
        this.prescriptionNo = dto.getOutpatientNo();
        this.doctorName = DoctorHelper.getDoctorNameById(dto.getOpenDoctorId());
        this.pharmacistName = DoctorHelper.getDoctorNameById(dto.getExamineDoctorId());
        this.checkPharmacistName = DoctorHelper.getDoctorNameById(dto.getReviewDoctorId());

        PatientQuery patientQuery = new PatientQuery();
        patientQuery.setBirthday(IdcardUtil.getBirthDate(idCard).getTime());
        patientQuery.formatSex(IdcardUtil.getGenderByIdCard(idCard));
        patientQuery.setName(dto.getPatientName());
        patientQuery.setPhone(AesEncryptUtil.desEncrypt(dto.getTelephone()));
        patientQuery.setIdNumber(idCard);
        patientQuery.formatRelationShip(dto.getRelationship());

        this.savePatientInfoRequest = patientQuery;
        JSONObject diagnosis = new JSONObject();
        diagnosis.put("diagnosisName",dto.getDiagnosticCode());
        prescriptionDiagnsList = new JSONArray();
        prescriptionDiagnsList.add(diagnosis);

        List<DrugQuery> drugQueryList = new ArrayList<>();
        for (WesternPrescriptionItemDTO item : dto.getItems()) {
            CodexJiuzt codex = item.getCodexJiuzt();
            DrugQuery drugQuery = new DrugQuery();
            drugQuery.setDrugCode(codex.getCode());
            drugQuery.setDrugDosageForm(codex.getMedicalPotionType());
            drugQuery.setDrugName(codex.getGeneralName());
            drugQuery.setDrugQty(item.getTotalDose() +"");
            drugQuery.setDrugQtyUnit(codex.getPackingUnit());
            drugQuery.setMedicationFrequency(item.getUseFrequency());

            drugQuery.setDrugRoute(item.getWayTo());
            drugQuery.setDrugDaysSupply(item.getDays().toString());
            drugQuery.setOnceDose(item.getSecondaryDose().toString());
            drugQuery.setOnceUnit(item.getDoseUnit());
            drugQueryList.add(drugQuery);
        }
        this.prescriptionDrugsList = drugQueryList;
    }

    /**
     * 患者性别：男性
     */
    public static final String PATIENT_GENDER_MALE = "M";
    /**
     * 患者性别：女性
     */
    public static final String PATIENT_GENDER_FEMALE = "F";

    public static final String SAVE_PATIENT_TYPE_SAVE = "1";

    public static final String SAVE_PATIENT_TYPE_NOT_SAVE = "0";
}
