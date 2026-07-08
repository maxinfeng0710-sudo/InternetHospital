package com.zeroy.huamei.hospital.doctor.vo;

import lombok.Data;

// 医生登陆后统计各个数目
@Data
public class StatisticsVO {
    private Integer numberToday;
    private Integer numberAll;
    private Integer numberWaiting;
    private Integer numberOnGoing;
    private Integer numberCancel;
    private Integer numberExamine;
}
