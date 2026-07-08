package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp;

import lombok.Data;
import org.apache.commons.lang.RandomStringUtils;

import java.io.Serializable;

/**
 * @author qyw
 */
@Data
public class ConsultationDetailsResult implements Serializable {

    //问诊单状态（1待接诊；2进行中；3已完成；4已取消）
    private Integer status;
    //互联网医院名称
    private String hospitalName;
    //医生姓名
    private String doctorName;
    //科室
    private String department;
    //医生所属医院
    private String doctorHospital;
    //处方图片URL
    private String rxPic;
    //处方ID
    private String rxId;
    //病历图片URL
    private String medicalRecordPic;
    //病历ID
    private String medicalRecordId;
    //处方开具时间 格式：yyyy-MM-dd HH:mm:ss
    private String rxTime;
    //病历开具时间 格式：yyyy-MM-dd HH:mm:ss
    private String medicalRecordTime;
    //问诊开始时间 格式：yyyy-MM-dd HH:mm:ss
    private String diagStartTime;
    //问诊结束时间 格式：yyyy-MM-dd HH:mm:ss
    private String diagEndTime;
}
