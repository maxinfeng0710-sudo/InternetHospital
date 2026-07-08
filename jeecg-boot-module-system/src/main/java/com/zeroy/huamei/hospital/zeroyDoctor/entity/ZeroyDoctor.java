package com.zeroy.huamei.hospital.zeroyDoctor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.doctor.dto.DoctorLicenseDTO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 医生信息
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Data
@TableName("zeroy_doctor")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_doctor对象", description="医生信息")
public class ZeroyDoctor implements Serializable {
    private static final long serialVersionUID = 1L;

	/**医生ID*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "医生ID", width = 15)
    @ApiModelProperty(value = "医生ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
	/**姓名*/
	@Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private String name;
	/**职称*/
	@Excel(name = "职称", width = 15, dicCode = "doctor_title")
	@Dict(dicCode = "doctor_title")
    @ApiModelProperty(value = "职称")
    private String professionalTitle;
	/**简介*/
	@Excel(name = "简介", width = 15)
    @ApiModelProperty(value = "简介")
    private String briefIntroduction;
	/**擅长*/
	@Excel(name = "擅长", width = 15)
    @ApiModelProperty(value = "擅长")
    private String specialty;
	@Excel(name = "是否推荐", width = 15)
    @ApiModelProperty(value = "是否推荐")
    private Boolean isRecommend;
	/**执业证书发证日期*/
	@Excel(name = "执业证书发证日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "执业证书发证日期")
    private java.util.Date operatingTime;
	/**头像*/
	@Excel(name = "头像", width = 15)
    @ApiModelProperty(value = "头像")
    private String avatar;
	/**图文费用*/
	@Excel(name = "图文费用", width = 15)
    @ApiModelProperty(value = "图文费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal imageFee;
	/**电话费用*/
	@Excel(name = "电话费用", width = 15)
    @ApiModelProperty(value = "电话费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal phoneFee;
	/**视频费用*/
	@Excel(name = "视频费用", width = 15)
    @ApiModelProperty(value = "视频费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal videoFee;
	/**接诊时段*/
	@Excel(name = "接诊时段", width = 15)
    @ApiModelProperty(value = "接诊时段")
    private String scgedule;
	/**资格证书编号*/
	@Excel(name = "资格证书编号", width = 15)
    @ApiModelProperty(value = "资格证书编号")
    private String certNumber;
	/**执业证书编号*/
	@Excel(name = "执业证书编号", width = 15)
    @ApiModelProperty(value = "执业证书编号")
    private String workNumber;
	/**手写签名图*/
	@Excel(name = "手写签名图", width = 15)
    @ApiModelProperty(value = "手写签名图")
    private String seaImg;
    @ApiModelProperty(value = "互联网医疗人员医疗责任险凭证 保单号")
    private String policyNo;
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "医疗责任险生效日期")
    private java.util.Date policyStartDate;
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "医疗责任险到期日期")
    private java.util.Date policyEndDate;
	/**createTime*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private java.util.Date createTime;
	/**updateTime*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "updateTime")
    private java.util.Date updateTime;
	/**createBy*/
    @ApiModelProperty(value = "createBy")
    private String createBy;
	/**updateBy*/
    @ApiModelProperty(value = "updateBy")
    private String updateBy;
	/**sysOrgCode*/
    @ApiModelProperty(value = "sysOrgCode")
    private String sysOrgCode;

    /**openId*/
    @ApiModelProperty(value = "openId")
    private String openId;

	/**
	 * 排班顺序
	 */
	private Integer schedule;
	/**
	 * 登录状态：1-在线；0-离线
	 */
	private Integer loginStatus;

    /**
     * 派单状态：1-在线；0-离线
     */
    private Integer dispatchesStatus;

    /**人脸：1-开启；0-关闭*/
    private Integer faceCompare;


    @JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

	public static final int LOGIN_STATUS_ONLINE = 1;
	public static final int LOGIN_STATUS_OFFLINE = 0;
	public static final String YAN_XIAO_YI_REDIS_PREFIX = "yanXiaoYiSessionId =";

    public ZeroyDoctor(){

    }

    public ZeroyDoctor(ZeroyDoctorListVO dto){
        this.avatar = dto.getAvatar();
        this.briefIntroduction= dto.getBriefIntroduction();
        this.certNumber= dto.getCertNumber();
        this.createBy= dto.getCreateBy();
        this.faceCompare= dto.getFaceCompare();
        this.id= dto.getId();
        this.imageFee=dto.getImageFee();
        this.isRecommend =dto.getIsShow();
        this.loginStatus=dto.getLoginStatus();
        this.name=dto.getName();
        this.openId=dto.getOpenId();
        this.operatingTime=dto.getOperatingTime();
        this.phoneFee= dto.getPhoneFee();
        this.policyEndDate= dto.getPolicyEndDate();
        this.policyNo=dto.getPolicyNo();
        this.policyStartDate= dto.getPolicyStartDate();
        this.professionalTitle= dto.getProfessionalTitle();
        this.scgedule = dto.getScgedule();
        this.schedule =dto.getSchedule();
        this.seaImg = dto.getSeaImg();
        this.specialty = dto.getSpecialty();
        this.sysOrgCode = dto.getSysOrgCode();
        this.updateBy = dto.getUpdateBy();
        this.updateTime= dto.getUpdateTime();
        this.userId = dto.getUserId();
        this.videoFee = dto.getVideoFee();
        this.workNumber = dto.getWorkNumber();
    }

}
