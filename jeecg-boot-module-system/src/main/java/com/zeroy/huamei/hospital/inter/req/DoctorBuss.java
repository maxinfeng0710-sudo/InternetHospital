package com.zeroy.huamei.hospital.inter.req;

import lombok.Data;

import java.util.Date;

@Data
public class DoctorBuss {

    /**
     * 单位ID
     */
    private String unitID;

    /**
     * 机构ID
     */
    private String organID;

    /**
     * 机构名称
     */
    private String organName;

    // 接口参数
    /**
     * 医生工作类型
     */
    private String doctorWorkType;

    /**
     * 医生ID（字符串类型，对应代码中toString()转换）
     */
    private String doctorID;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 医生证件ID（如身份证号）
     */
    private String doctorCertID;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 申请日期
     */
    private Date applyDate;

    /**
     * 标记备案或者注销。0 不备
     * 案或取消备案，1 备案， 未
     * 备案或取消备案将禁止开
     * 展服务
     */
    private int filingMark;
}
