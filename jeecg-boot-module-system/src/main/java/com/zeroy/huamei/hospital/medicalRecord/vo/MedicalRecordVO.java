package com.zeroy.huamei.hospital.medicalRecord.vo;

import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.patient.vo.PatientVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionWithItemsVO;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 医生编辑完处方后，回显数据使用。含有病历信息及处方单信息
 */
@Data
public class MedicalRecordVO implements Serializable {
    private static final long serialVersionUID = 1L;

	private PatientVO patient;
	public void setPatient(Familyfiles patient){
		this.patient = new PatientVO();
		this.patient.setName(patient.getName());
		this.patient.setSex(patient.obtainSexStr());
		this.patient.setAge(patient.obtainAge());
	}

	// 主述
	private String mainStatement;
	// 诊断
	private String diagnosis;
	// 证型  中药
	private String syndromeType;
	// 现病史
	private String historyOfPresentIllness;
	// 体重
	private String weight;
	// 既往史
	private String pastHistory;
	// 家族史
	private String familyHistory;
	// 过敏史
	private String allergyHistory;
	// 建议
	private String suggest;
	// 医嘱
	private String doctorAdvice;
	// 处方
	List<PrescriptionWithItemsVO> prescriptions;

	public MedicalRecordVO(){}

	public MedicalRecordVO(MedicalRecord record){
		this.mainStatement = record.getMainStatement();
		this.diagnosis = record.getDiagnosis();
		this.syndromeType = record.getSyndromeType();
		this.historyOfPresentIllness = record.getHistoryOfPresentIllness();
		this.weight = record.getWeight();
		this.pastHistory = record.getPastHistory();
		this.familyHistory = record.getFamilyHistory();
		this.allergyHistory = record.getAllergyHistory();
		this.suggest = record.getSuggest();
		this.doctorAdvice = record.getDoctorAdvice();
		this.prescriptions = new ArrayList<>();
	}
}
