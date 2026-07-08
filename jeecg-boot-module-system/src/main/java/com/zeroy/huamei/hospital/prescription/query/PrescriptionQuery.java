package com.zeroy.huamei.hospital.prescription.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class PrescriptionQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    // 订单状态
    private Integer orderStatus;

    // 就诊人姓名
    private String name;

    // 就诊人身份证
    private String idCard;

    // 就诊人手机号
    private String telephone;

    private Integer source;

    // 状态  1-待支付；2-配货中；3-配送中；8-已完成；9-已过期
    private Integer status;

    private Integer channel;

    private Integer pageNo;
    private Integer pageSize;

    private String patientName;

    // 三方单号
    private String thirdPartyId;

    //用户端处方ID
    private String huameiOrderId;


    // 开处方时间开始
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date openingDateBegin;

    // 开处方时间结束
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date openingDateEnd;


    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
