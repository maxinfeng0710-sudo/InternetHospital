package com.zeroy.huamei.hospital.prescription.req;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class PrescriptionQueryReq {

    private Long id;

    // 就诊人姓名
    private String name;

    // 状态  1-待支付；2-配货中；3-配送中；8-已完成；9-已过期
    private Integer status;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
