package com.zeroy.huamei.hospital.prescription.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 处方
 * @Author: lty
 * @Date: 2023-03-09
 */
@Data
@TableName("prescription")
public class Prescription implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 问诊ID
     */
    @Excel(name = "问诊ID", width = 15)
    @ApiModelProperty(value = "问诊ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long interrogationId;
    /**
     * 处方开立日期
     */
    @Excel(name = "处方开立日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "处方开立日期")
    private Date openingDate;
    /**
     * 疾病诊断编码
     */
    @Excel(name = "疾病诊断编码", width = 15)
    @ApiModelProperty(value = "疾病诊断编码")
    private String diagnosticCode;
    /**
     * 开方医生ID
     */
    @Excel(name = "开方医生ID", width = 15)
    @ApiModelProperty(value = "开方医生ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long openDoctorId;
    /**
     * 审方药师ID
     */
    @Excel(name = "审方药师ID", width = 15)
    @ApiModelProperty(value = "审方药师ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long examineDoctorId;
    /**
     * 复核药师ID
     */
    @Excel(name = "复核药师ID", width = 15)
    @ApiModelProperty(value = "复核药师ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long reviewDoctorId;
    /**
     * 处方备注信息
     */
    @Excel(name = "处方备注信息", width = 15)
    @ApiModelProperty(value = "处方备注信息")
    private String remark;
    /**
     * 状态
     */
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private Integer status;
    /**
     * 意见
     */
    @Excel(name = "意见", width = 15)
    @ApiModelProperty(value = "意见")
    private String suggest;
    /**
     * 药品来源
     */
    @Excel(name = "药品来源", width = 15)
    @ApiModelProperty(value = "药品来源")
    private Integer medicalSource;
    /**
     * CA签名后pdf外网访问路径
     */
    @Excel(name = "CA签名后pdf外网访问路径", width = 15)
    @ApiModelProperty(value = "CA签名后pdf外网访问路径")
    private String caPdfFileUrl;
    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    /**
     * 修改时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
    @Excel(name = "初审处方时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "初审处方时间")
    private Date examineTime;

    @Excel(name = "复审处方时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "复审处方时间")
    private Date reviewTime;
    /**
     * pdf处方笺位置
     */
    @ApiModelProperty(value = "pdf处方笺位置")
    private String pdfPath;

    @ApiModelProperty(value = "门诊病历-转换过图片")
    private String urlImages;

    /**
     * 药品费
     */
    private BigDecimal medicalAmount;

    /**
     * 代煎费
     */
    private BigDecimal decoctingAmount;

    /**
     * 总价
     */
    @Excel(name = "总价", width = 15)
    @ApiModelProperty(value = "总价")
    private BigDecimal totalPrice;

    @Excel(name = "初审处方拒绝时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "初审处方拒绝时间")
    private Date preliminaryExaminationReasonTime;


    /**
     * 上传监管标识
     */
    private Integer hcStatus;

    /**
     * 订单支付状态
     */
    private Integer orderStatus;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "退款时间")
    private Date refundTime;

    /**
     * 物流状态
     */
    private Integer expressStatus;

    private String doctorAdvice;

    /**
     * 处方文件保存到监管平台的id
     */
    private String pdfFileHcId;

    /**
     * 处方文件保存到监管平台的id
     */
    private String pdfFileHcNewId;

    /**
     * 病历文件保存到监管平台的id
     */
    private String medicalFileHcId;

    /**
     * 病历文件保存到监管平台的id
     */
    private String medicalFileHcNewId;

    // 处方类型：1-西药；3-草药
    private Integer recipeType;


    /**
     * 5分钟处方发送状态 0 1
     */
    @Excel(name = "处方发送状态", width = 15)
    @ApiModelProperty(value = "处方发送状态")
    private Integer sendStatue;

    @TableField(exist = false)
    private String reimbursementAmount;

    /**
     * 退款备注信息
     */
    private String refundRemark;

    /**
     * 回传状态  null:未回传 1:已回传
     */
    private Integer callbackStatus;


    public Prescription() {
    }

    public Prescription(MedicalRecord record) {
        this.interrogationId = record.getInterrogationId();
        this.openingDate = new Date();
        this.diagnosticCode = record.getDiagnosticCode();
        this.openDoctorId = record.getDoctorId();
        this.suggest = record.getSuggest();
        this.doctorAdvice = record.getDoctorAdvice();
        this.status = ConstantUtil.PRESCRIPTION_STATUS_WAIT;
        this.createTime = new Date();
        this.updateTime = new Date();
        this.hcStatus = ConstantUtil.PRESCRIPTION_HC_STATUS_NOT_UPLOAD;
        this.orderStatus = ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID;
        this.expressStatus = ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING;
    }

    public static final int RECIPE_TYPE_WESTERN = 1;
    public static final int RECIPE_TYPE_CHINESE = 3;
}
