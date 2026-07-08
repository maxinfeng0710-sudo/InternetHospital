package com.zeroy.huamei.hospital.zeroyUserinfo.req;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.List;

@Data
public class DoctorBatchEditReq implements Serializable {

    //医生表主键ID
    private List<String> selectedRowKeys;

    //接诊渠道确认
    private Boolean editReceptionChannel;
    //替换 replace 删除 delete
    private String receptionChannelMode;
    //渠道
    private List<String> channel;

    //是否启用确认
    private Boolean editEnable;
    //是否启用确认 是 否
    private Boolean isEnabled;

    //是否备案确认
    private Boolean editFiling;
    //是否备案确认 是 否
    private Boolean isBackUp;

    //是否开启电话提醒
    private Boolean editFreeCallRemind;
    //是否开启电话提醒 是 否
    private Boolean isOpenTelephoneReminder;
    /**
     * 电话通知时间范围
     */
    private Integer telephoneReminderBeginMinute;
    private Integer telephoneReminderBeginHour;
    private Integer telephoneReminderEndMinute;
    private Integer telephoneReminderEndHour;

    //是否开启短信提醒
    private Boolean editClosingRemind;
    //是否开启短信提醒  是否
    private Boolean smsAlerts;

    //医责险
    private Boolean editInsurance;
    //保单号
    private String policyNo;
    @ApiModelProperty(value = "医疗责任险生效日期")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private java.util.Date policyStartDate;
    @ApiModelProperty(value = "医疗责任险到期日期")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private java.util.Date policyEndDate;


}
