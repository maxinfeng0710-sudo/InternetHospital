package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp;

import lombok.Data;

import java.io.Serializable;

/**
 * @author qyw
 */
@Data
public class SynchronousConsultationResult implements Serializable {

    //合作方问诊单ID
    private String diagId;
    //诊单状态（1已接诊进行中；2已结束；3已取消；4已开单据；）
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
    //病历图片URL
    private String medicalRecordPic;
    //处方开具时间 格式：yyyy-MM-dd HH:mm:ss
    private String rxTime;
    //病历开具时间 格式：yyyy-MM-dd HH:mm:ss
    private String medicalRecordTime;
    //问诊开始时间 格式：yyyy-MM-dd HH:mm:ss
    private String diagStartTime;
    //问诊结束时间 格式：yyyy-MM-dd HH:mm:ss
    private String diagEndTime;
    //异常原因描述
    private String description;
    //处方ID
    private String rxId;
    //病历ID
    private String medicalRecordId;

    //诊单状态（1已接诊进行中；2已结束；3已取消；4已开单据；）
    public static int RESULT_STATUE_1 = 1;

    public static int RESULT_STATUE_2 = 2;

    public static int RESULT_STATUE_3 = 3;

    public static int RESULT_STATUE_4 = 4;
}
