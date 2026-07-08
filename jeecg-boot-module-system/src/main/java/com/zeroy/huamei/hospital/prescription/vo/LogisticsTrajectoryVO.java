package com.zeroy.huamei.hospital.prescription.vo;

import lombok.Data;

import java.util.Date;

/**
 * @author qyw
 * 后台管理平台——物流轨迹
 */
@Data
public class LogisticsTrajectoryVO {

    /**
     * 节点描述，长度1-100
     */
    private String operationRemark;
    /**
     * 操作时间
     */
    private Date operationTime;

}
