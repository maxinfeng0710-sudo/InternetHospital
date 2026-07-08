package com.zeroy.huamei.hospital.jdXianXia.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 京东线下数据
 * @Author: zeroy-cloud
 * @Date:   2025-05-26
 * @Version: V1.0
 */
@Data
@TableName("zeroy_jdxianxia")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_jdxianxia对象", description="京东线下数据")
public class JdXianXia implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "id", width = 15)
    @ApiModelProperty(value = "id")
    private String id;
	/**京东用户ID*/
	@Excel(name = "唯一ID", width = 15)
    @ApiModelProperty(value = "唯一ID")
    private String userId;
    /**问诊时间*/
    @Excel(name = "问诊时间", width = 15)
    @ApiModelProperty(value = "问诊时间")
    private String consultationTime;
    /**主诉*/
    @Excel(name = "主诉", width = 15)
    @ApiModelProperty(value = "主诉")
    private String chiefComplaint;
    /**批次号*/
    @Excel(name = "批次号", width = 15)
    @ApiModelProperty(value = "批次号")
    private String diagId;
    /**购买链接*/
    @Excel(name = "购买链接", width = 15)
    @ApiModelProperty(value = "购买链接")
    private String buyUrl;

    /**患者信息**/
    @Excel(name = "使用人姓名", width = 15)
    @ApiModelProperty(value = "使用人姓名")
    private String patientName;

    @Excel(name = "使用人证件类型", width = 15)
    @ApiModelProperty(value = "使用人证件类型")
    private String idCardType;

    @Excel(name = "使用人证件号", width = 15)
    @ApiModelProperty(value = "使用人证件号")
    private String idCardNo;

    @Excel(name = "使用人生日", width = 15, importFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "使用人生日")
    private String birthday;

    @Excel(name = "使用人性别", width = 15)
    @ApiModelProperty(value = "使用人性别")
    private String sex;

    @Excel(name = "主被保险人手机号", width = 15)
    @ApiModelProperty(value = "主被保险人手机号")
    private String mobile;

    /**监护人信息**/

    @Excel(name = "主被保险人姓名", width = 15)
    @ApiModelProperty(value = "主被保险人姓名")
    private String guardianName;

    @Excel(name = "主被保险人证件类型", width = 15)
    @ApiModelProperty(value = "主被保险人证件类型")
    private String guardianInfoIdCardType;

    @Excel(name = "主被保险人证件号", width = 15)
    @ApiModelProperty(value = "主被保险人证件号")
    private String guardianInfoIdCardNo;

    @Excel(name = "主被保险人性别", width = 15)
    @ApiModelProperty(value = "主被保险人性别")
    private String guardianInfoSex;

    /**SKU清单**/

    /**SKUID*/
    @Excel(name = "SKUID", width = 15)
    @ApiModelProperty(value = "SKUID")
    private String skuId;

    /**SKU名称*/
    @Excel(name = "SKU名称", width = 15)
    @ApiModelProperty(value = "SKU名称")
    private String skuName;

    /**药品通用名*/
    @Excel(name = "药品通用名", width = 15)
    @ApiModelProperty(value = "药品通用名")
    private String genericName;

    /**购买数量*/
    @Excel(name = "购买数量", width = 15)
    @ApiModelProperty(value = "购买数量")
    private Integer skuNum;

    /**规格*/
    @Excel(name = "规格", width = 15)
    @ApiModelProperty(value = "规格")
    private String spec;

    /**单位*/
    @Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String unit;

    /**批准文号*/
    @Excel(name = "批准文号", width = 15)
    @ApiModelProperty(value = "批准文号")
    private String authorizedNo;

    /**生产厂家*/
    @Excel(name = "生产厂家", width = 15)
    @ApiModelProperty(value = "生产厂家")
    private String manufacturer;

    /**确诊疾病名称**/
    @Excel(name = "用户选中的疾病名称", width = 15)
    @ApiModelProperty(value = "用户选中的疾病名称")
    private String diseaseName;

    /**健康建议，非药场景必传*/
    @Excel(name = "健康建议", width = 15)
    @ApiModelProperty(value = "健康建议")
    private String healthAdvice;

    /**SKU 类型（1处方药，2OTC，3非药品）*/
    @Excel(name = "SKU 类型", width = 15)
    @ApiModelProperty(value = "SKU 类型")
    private String skuType;

    /**是否发送（1发送 0未发送）*/
    @Excel(name = "是否发送（1发送 0未发送）", width = 15)
    @ApiModelProperty(value = "是否发送（1发送 0未发送）")
    private String sendStatue;

    /**问诊单号*/
    @Excel(name = "问诊单号", width = 15)
    @ApiModelProperty(value = "问诊单号")
    private String interrogationId;

    /**病厉URL*/
    @TableField(exist = false)
    @Excel(name = "病厉URL", width = 15)
    private String bingli;

    /**拒绝原因*/
    @TableField(exist = false)
    @Excel(name = "拒绝原因", width = 15)
    private String reasonRejection;

    /**处方URL*/
    @TableField(exist = false)
    @Excel(name = "处方URL", width = 15)
    private String chufang;

    /**处方拒绝原因*/
    @TableField(exist = false)
    @Excel(name = "处方拒绝原因", width = 15)
    private String remark;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 25, exportFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

}
