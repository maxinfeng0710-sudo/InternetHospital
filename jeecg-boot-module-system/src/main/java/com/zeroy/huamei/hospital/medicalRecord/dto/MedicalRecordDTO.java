package com.zeroy.huamei.hospital.medicalRecord.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Description: 门诊病例
 * @Author: zeroy-cloud
 * @Date:   2021-07-15
 * @Version: V1.0
 */
@Data
@TableName("zeroy_medical_record")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_medical_record对象", description="门诊病例")
public class MedicalRecordDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	/**ID*/
	@ApiModelProperty(value = "ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	/**疾病*/
	@Excel(name = "疾病", width = 15)
	@ApiModelProperty(value = "疾病")
	private String disease;

	/**诊断*/
	@Excel(name = "诊断", width = 15)
    @ApiModelProperty(value = "诊断")
    private String diagnosis;

	// 证型  中药
	private List<String> syndromeType;

	/**主述*/
	@Excel(name = "主述", width = 15)
    @ApiModelProperty(value = "主述")
    private String mainStatement;
	/**现病史*/
	@Excel(name = "现病史", width = 15)
    @ApiModelProperty(value = "现病史")
    private String historyOfPresentIllness;
	/**既往史*/
	@Excel(name = "既往史", width = 15)
    @ApiModelProperty(value = "既往史")
    private String pastHistory;
	/**家族史*/
	@Excel(name = "家族史", width = 15)
    @ApiModelProperty(value = "家族史")
    private String familyHistory;
	/**过敏史*/
	@Excel(name = "过敏史", width = 15)
    @ApiModelProperty(value = "过敏史")
    private String allergyHistory;
	/**体格检查*/
	@Excel(name = "体格检查", width = 15)
    @ApiModelProperty(value = "体格检查")
    private String medicalExamination;
	/**辅助检查*/
	@Excel(name = "辅助检查", width = 15)
    @ApiModelProperty(value = "辅助检查")
    private String auxiliaryExamination;
	/**就诊时间*/
	@Excel(name = "就诊时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "就诊时间")
    private Date treatmentTime;

	/**病例开具时间*/
	@Excel(name = "病例开具时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "病例开具时间")
	private Date medicalRecordTime;

	/**就诊科室*/
	@Excel(name = "就诊科室", width = 15)
    @ApiModelProperty(value = "就诊科室")
    private String treatmentDepartment;
	/**建议*/
	@Excel(name = "建议", width = 15)
	@ApiModelProperty(value = "建议")
	private String suggest;
	/**医嘱*/
	@Excel(name = "医嘱", width = 15)
	@ApiModelProperty(value = "医嘱")
	private String doctorAdvice;
	/**问诊ID*/
	@Excel(name = "问诊ID", width = 15)
    @ApiModelProperty(value = "问诊ID")
	@JsonSerialize(using = ToStringSerializer.class)
    private Long interrogationId;
	/**医生ID*/
	@Excel(name = "医生ID", width = 15)
    @ApiModelProperty(value = "医生ID")
	@JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
	/**诊断编码*/
	@Excel(name = "诊断编码", width = 15)
    @ApiModelProperty(value = "诊断编码")
    private String diagnosticCode;
	/**体重*/
	@Excel(name = "体重", width = 15)
    @ApiModelProperty(value = "体重")
    private String weight;
	/**就诊人ID*/
	@Excel(name = "就诊人ID", width = 15)
    @ApiModelProperty(value = "就诊人ID")
	@JsonSerialize(using = ToStringSerializer.class)
    private Long familyfilesId;
	/**门诊编号*/
	@Excel(name = "门诊编号", width = 15)
    @ApiModelProperty(value = "门诊编号")
    private String outpatientNo;
}
