package com.zeroy.huamei.hospital.zeroyAdverseEvent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 不良记录表
 * @Author: zeroy-cloud
 * @Date:   2024-10-15
 * @Version: V1.0
 */
@Data
@TableName("zeroy_adverse_event ")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "zeroy_adverse_event对象", description = "不良记录")
public class ZeroyAdverseEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "不良记录ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @Dict(dicCode = "business_type")
    @ApiModelProperty(value = "上报事件业务类型")
    private String businessType;

    @Dict(dicCode = "patient_name")
    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @Dict(dicCode = "mobile")
    @ApiModelProperty(value = "患者电话")
    private String mobile;

    @Dict(dicCode = "event_description")
    @ApiModelProperty(value = "事件描述")
    private String eventDescription;

    @ApiModelProperty(value = "事件发生时间")
    private Date eventDate;

    @Dict(dicCode = "event_reason")
    @ApiModelProperty(value = "发生的主要原因")
    private String eventReason;

    @Dict(dicCode = "take_steps")
    @ApiModelProperty(value = "采取的措施")
    private String takeSteps;

    @Dict(dicCode = "damage_degree")
    @ApiModelProperty(value = "患者的损害程度描述")
    private String damageDegree;

    @Dict(dicCode = "improvements")
    @ApiModelProperty(value = "后续改进措施")
    private String improvements;

    @Dict(dicCode = "report_dept")
    @ApiModelProperty(value = "上报科室")
    private String reportDept;

    @Dict(dicCode = "report_person")
    @ApiModelProperty(value = "上报人")
    private String reportPerson;

    @ApiModelProperty(value = "事件上报时间")
    private Date reportDate;

    @ApiModelProperty(value = "数据上传时间")
    private Date uploadTime;

}
