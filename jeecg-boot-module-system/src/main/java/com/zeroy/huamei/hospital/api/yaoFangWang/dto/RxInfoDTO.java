package com.zeroy.huamei.hospital.api.yaoFangWang.dto;

import lombok.Data;
import java.util.List;

/**
 * 处方信息子实体
 */
@Data
public class RxInfoDTO {
    /**
     * 处方编号
     */
    private String rp_no;

    /**
     * 患者主诉
     */
    private String description;
    /**
     * 科室名称
     */
    private String department_name;
    /**
     * 医生姓名
     */
    private String doctor_name;

    /**
     * 医生职位
     */
    private String doctor_position;

    /**
     * 医生所在医院
     */
    private String doctor_hospital;

    /**
     * 医院等级
     */
    private String doctor_hospital_level;

    /**
     * 医嘱/医生建议
     */
    private String enjoin;
    /**
     * 诊断结果
     */
    private String diagnostic_result;
    /**
     * 审核药师名称
     */
    private String audit_pharmacist_name;
    /**
     * 药师审方时间
     */
    private String audit_pharmacist_time;
    /**
     * 开方时间
     */
    private String rx_start_time;
    /**
     * 处方过期时间
     */
    private String rx_end_time;
    /**
     * 处方文件URL
     */
    private String rp_file_stamp_file_url;
    /**
     * 疾病信息列表
     */
    private List<DiseaseDTO> disease_list;
    /**
     * 用药人信息列表
     */
    private PatientInfoDTO patient_info;

    /**
     * 处方药品信息
     */
    private List<MedicineOrderDTO> rx_medicine_list ;
}
