package com.zeroy.huamei.hospital.quoteinterrogation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Descrtion: 问诊
 * @Author: lty
 * @Date: 2023-03-09
 */
@Data
@TableName("zeroy_quote_interrogation")
public class  QuoteInterrogation implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 患者
     */
    @Excel(name = "患者", width = 15)
    @ApiModelProperty(value = "患者")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long personId;
    /**
     * 门诊编号
     */
    @Excel(name = "门诊编号", width = 15)
    @ApiModelProperty(value = "门诊编号")
    private String outpatientNo;
    /**
     * 问题
     */
    @Excel(name = "问题", width = 15)
    @ApiModelProperty(value = "问题")
    private String interrogationQuestion;
    /**
     * 报价
     */
    @Excel(name = "报价", width = 15)
    @ApiModelProperty(value = "报价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal interrogationPrice;
    /**
     * 接诊状态
     */
    @Excel(name = "接诊状态", width = 15, dicCode = "inter_state")
    @Dict(dicCode = "inter_state")
    @ApiModelProperty(value = "接诊状态")
    private Integer interrogationState;
    /**
     * 接诊医生
     */
    @Excel(name = "接诊医生", width = 15)
    @ApiModelProperty(value = "接诊医生")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
    /**
     * 接诊时间
     */
    @Excel(name = "接诊时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "接诊时间")
    private Date receiveTime;
    /**
     * 问诊类型
     */
    @Excel(name = "问诊类型", width = 15, dicCode = "inter_type")
    @Dict(dicCode = "inter_type")
    @ApiModelProperty(value = "问诊类型")
    private Integer interrogationType;
    /**
     * 支付状态
     */
    @Excel(name = "支付状态", width = 15, dicCode = "m_type")
    @Dict(dicCode = "m_type")
    @ApiModelProperty(value = "支付状态")
    private Integer mType;
    /**
     * 有效结束时间
     */
    @Excel(name = "有效结束时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "有效结束时间")
    private Date consultationEndTime;
    /**
     * 就诊人ID
     */
    @Excel(name = "就诊人ID", width = 15)
    @ApiModelProperty(value = "就诊人ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long familyfilesId;
    /**
     * 是否已评价
     */
    @Excel(name = "是否已评价", width = 15)
    @ApiModelProperty(value = "是否已评价")
    private Boolean isPj;
    /**
     * 上次就诊时间
     */
    @Excel(name = "上次就诊时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "上次就诊时间")
    private Date lastConsultationTime;
    /**
     * 上次就诊医院
     */
    @Excel(name = "上次就诊医院", width = 15)
    @ApiModelProperty(value = "上次就诊医院")
    private String lastHospitalVisit;
    /**
     * 上次就诊诊断结论
     */
    @Excel(name = "上次就诊诊断结论", width = 15)
    @ApiModelProperty(value = "上次就诊诊断结论")
    private String lastDiagnosis;
    /**
     * wxId
     */
    @Excel(name = "wxId", width = 15)
    @ApiModelProperty(value = "wxId")
    private String wxId;
    /**
     * 是否复诊
     */
    @Excel(name = "是否复诊", width = 15)
    @ApiModelProperty(value = "是否复诊")
    private Boolean isFurtherConsultation;
    /**
     * 回复
     */
    @Excel(name = "回复", width = 15)
    @ApiModelProperty(value = "回复")
    private Boolean isReply;
    /**
     * 患病时间
     */
    @Excel(name = "患病时间", width = 15)
    @ApiModelProperty(value = "患病时间")
    private String timeOfOnset;
    /**
     * 服务类型
     */
    @Excel(name = "服务类型", width = 15, dicCode = "service_type")
    @Dict(dicCode = "service_type")
    @ApiModelProperty(value = "服务类型")
    private Integer serviceType;
    /**
     * 次数
     */
    @Excel(name = "次数", width = 15)
    @ApiModelProperty(value = "次数")
    private Integer chatCount;
    /**
     * createTime
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private Date createTime;
    /**
     * updateTime
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "updateTime")
    private Date updateTime;

    /**
     * reasonTime 拒绝时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "reasonTime")
    private Date reasonTime;

    // AIA定制服务费状态
    private Integer feeStatus;



    /** 医生建议 **/
    private String suggest;
    /** 业务系统是否有效 **/
    private Boolean businessIsEnabled;
    /** 业务系统无效原因 **/
    private String invalidReason;
    /** 业务系统卡号 **/
    private String businessCardNumber;
    /** 业务系统用户ID **/
    private String businessUserId;
    /** 业务系统video_record表ID **/
    private String videoId;
    /** 是否必须要问诊小结 **/
    private Boolean needSummary;
    // 问诊支付单号
    private String orderNo;
    // 来源：98-华美业务系统；99-浩瀚众康；103-暖哇；104-中建；
    private String source;
    // 三方业务ID
    private String thirdPartyId;
    // 病史
    private String medicalHistory;

    // 地址ID
    private Long addressId;
//    null是未替换地址  有值是替换过地址
    private Long addressDoctorId;
    // 微保临时地址ID
    private Integer addressTmpId;

    /** 拒绝原因**/
    private String reasonRejection;

    // 购买链接示例：https://xxxxxx?diagId=供应商问诊单ID  京东
    private String buyUrl;

    /**状态*/
    @ApiModelProperty(value = "状态 1 提交 0 未提交")
    private Integer statue;

    //确认地址
    private String confirmAddress;

}
