package com.zeroy.huamei.hospital.inter.req;

import lombok.Data;

import java.util.Date;

@Data
public class OrganBuss {
// 通用参数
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

    // 接口业务参数
    /**
     * 主体名称（如机构下属部门/科室名称）
     */
    private String subjectName;

    /**
     * 主体编码（如机构下属部门/科室编码）
     */
    private String subjectCode;

    /**
     * 申请日期
     */
    private Date applyDate;

    //标记备案或者注销。0 不备
    //案或取消备案，1 备案， 未
    //备案或取消备案将禁止开
    //展服务
    private int filingMark;
}
