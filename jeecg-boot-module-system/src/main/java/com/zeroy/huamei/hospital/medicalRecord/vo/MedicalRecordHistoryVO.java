package com.zeroy.huamei.hospital.medicalRecord.vo;

import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.patient.vo.PatientVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionWithItemsVO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 医生开处方前查看历史处方记录
 */
@Data
public class MedicalRecordHistoryVO extends MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;

	private PatientVO patient;
	public void setPatient(Familyfiles patient){
		this.patient = new PatientVO();
		this.patient.setName(patient.getName());
		this.patient.setSex(patient.obtainSexStr());
		this.patient.setAge(patient.obtainAge());
	}
	// 处方
	List<PrescriptionWithItemsVO> prescriptions;

	private String doctorName;

	private String doctorSign;

	private Integer recipeType;
}
