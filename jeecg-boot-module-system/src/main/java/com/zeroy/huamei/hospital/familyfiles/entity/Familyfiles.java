package com.zeroy.huamei.hospital.familyfiles.entity;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.InterviewDataDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.FamilyfilesAddDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 患者档案关系
 * @Author: zeroy-cloud
 * @Date:   2021-07-14
 * @Version: V1.0
 */
@Data
@TableName("ZEROY_familyfiles")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ZEROY_familyfiles对象", description="患者档案关系")
public class Familyfiles implements Serializable {
    private static final long serialVersionUID = 1L;

	/**家庭档案ID*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "家庭档案ID", width = 15)
    @ApiModelProperty(value = "家庭档案ID")
	@JsonSerialize(using = ToStringSerializer.class)
    private Long id;
	/**建档时间*/
	@Excel(name = "建档时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "建档时间")
    private Date createTime;
	/**患者ID*/
	@Excel(name = "患者ID", width = 15)
    @ApiModelProperty(value = "患者ID")
	@JsonSerialize(using = ToStringSerializer.class)
    private Long personId;
	/**姓名*/
	@Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private String name;
	/**手机号*/
	@Excel(name = "手机号", width = 15)
    @ApiModelProperty(value = "手机号")
    private String telephone;

	/**患者联系电话*/
	@Excel(name = "患者联系电话", width = 15)
	@ApiModelProperty(value = "患者联系电话")
	private String patientTelephone;
	/**身高*/
	@Excel(name = "身高", width = 15)
    @ApiModelProperty(value = "身高")
    private String height;
	/**体重*/
	@Excel(name = "体重", width = 15)
    @ApiModelProperty(value = "体重")
    private String weight;
	/**婚姻状况*/
	@Excel(name = "婚姻状况", width = 15)
    @ApiModelProperty(value = "婚姻状况")
    private String maritalStatus;
	/**血型*/
	@Excel(name = "血型", width = 15)
    @ApiModelProperty(value = "血型")
    private String bloodType;
	/**过敏史*/
	@Excel(name = "过敏史", width = 15)
    @ApiModelProperty(value = "过敏史")
    private String allergyHistory;
	/**家庭病史*/
	@Excel(name = "家庭病史", width = 15)
    @ApiModelProperty(value = "家庭病史")
    private String familyHistory;
	/**过往病史*/
	@Excel(name = "过往病史", width = 15)
    @ApiModelProperty(value = "过往病史")
    private String historyMedical;
	/**个人习惯*/
	@Excel(name = "个人习惯", width = 15)
    @ApiModelProperty(value = "个人习惯")
    private String habit;
	/**关系*/
	@Excel(name = "关系", width = 15)
    @ApiModelProperty(value = "关系")
    private String relationship;
	/**身份证*/
	@Excel(name = "身份证", width = 15)
    @ApiModelProperty(value = "身份证")
    private String idCard;
	/**身份证正面图片*/
	@Excel(name = "身份证正面图片", width = 15)
    @ApiModelProperty(value = "身份证正面图片")
    private String idCardFront;
	/**身份证反面图片*/
	@Excel(name = "身份证反面图片", width = 15)
    @ApiModelProperty(value = "身份证反面图片")
    private String idCardBack;
	/**监护人身份证号*/
	@Excel(name = "监护人身份证号", width = 15)
    @ApiModelProperty(value = "监护人身份证号")
    private String supervisionIdCard;
	/**监护人姓名*/
	@Excel(name = "监护人姓名", width = 15)
    @ApiModelProperty(value = "监护人姓名")
    private String supervisionName;
	/**监护人手机号*/
	@Excel(name = "监护人手机号", width = 15)
    @ApiModelProperty(value = "监护人手机号")
    private String supervisionPhone;
	/**nationId*/
	@Excel(name = "nationId", width = 15)
    @ApiModelProperty(value = "nationId")
    private String nationId;
	/** 综合业务系统用户ID **/
	private String businessUserId;
	/** 综合业务系统患者ID **/
	private String businessPatientId;
	/**眼小医会员id*/
	private String yanxiaoyiUid;

	/**
	 * 1-身份证；2-护照；3-军官证；4-台胞证；5-同乡证；99-其它
	 */
	private Integer idCardType;
	/**
	 * 1-男；2-女
	 */
	private Integer sex;
	// 生日
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date birthday;

	public String obtainSexStr(){
		if (this.sex != null) {
			return this.sex == Familyfiles.SEX_MALE ? "男" : "女";
		}
		if (this.idCardType == Familyfiles.ID_CARD_TYPE_ID) {
			String idCard = AesEncryptUtil.desEncrypt(this.idCard);
			if (IdcardUtil.isValidCard(idCard)) {
				return IdcardUtil.getGenderByIdCard(idCard) == 1 ? "男" : "女";
			}
		}
		return "未知";
	}

	public Integer obtainAge(){
		if (this.birthday != null) {
			return DateUtil.ageOfNow(this.birthday);
		}
		if (this.idCardType == Familyfiles.ID_CARD_TYPE_ID) {
			String idCard = AesEncryptUtil.desEncrypt(this.idCard);
			if (IdcardUtil.isValidCard(idCard)) {
				return IdcardUtil.getAgeByIdCard(idCard);
			}
		}
		return null;
	}

	/**
	 * 身份证
	 */
	public static final int ID_CARD_TYPE_ID = 1;
	/**
	 * 护照
	 */
	public static final int ID_CARD_TYPE_PASSPORT = 2;
	/**
	 * 军官证
	 */
	public static final int ID_CARD_TYPE_CERTIFICATE_OF_OFFICERS = 3;
	/**
	 * 台胞证
	 */
	public static final int ID_CARD_TYPE_TAIWAN_COMPATRIOT_CERTIFICATE = 4;
	/**
	 * 同乡证
	 */
	public static final int ID_CARD_TYPE_FELLOW_TOWNSMAN_CERTIFICATE = 5;
	/**
	 * 其它
	 */
	public static final int ID_CARD_TYPE_OTHER = 99;

	public static final int SEX_MALE = 1;
	public static final int SEX_FEMALE = 0;

	public Familyfiles(){}

	public Familyfiles(FamilyfilesAddDTO info) {
		this.relationship = info.getRelationship();
		this.name = info.getName();
		this.idCard = AesEncryptUtil.encrypt(info.getIdCard());
		this.telephone = AesEncryptUtil.encrypt(info.getTelephone());
		this.supervisionName = info.getSupervisionName();
		this.supervisionIdCard = info.getSupervisionIdCard();
		this.supervisionPhone = info.getSupervisionPhone();
		this.businessUserId = info.getBusinessUserId();
		this.idCardType = info.getIdCardType();
		if (idCardType == ID_CARD_TYPE_ID) {
			this.sex = IdcardUtil.getGenderByIdCard(info.getIdCard());
			this.birthday = IdcardUtil.getBirthDate(info.getIdCard());
		} else {
			this.sex = info.getSex();
			this.birthday = info.getBirthday();
		}
	}

	public Familyfiles(InterviewDataDTO info) {
		this.relationship = info.getRelationship();
		this.name = info.getName();
		this.idCard = AesEncryptUtil.encrypt(info.getIdCard());
		this.telephone = AesEncryptUtil.encrypt(info.getTelephone());
		this.patientTelephone = info.getPatientTelephone();
		this.idCardType = info.getIdCardType();
		this.supervisionName = info.getSupervisionName();
		this.supervisionIdCard = info.getSupervisionIdCard();
		this.supervisionPhone = info.getSupervisionPhone();
		if (idCardType == ID_CARD_TYPE_ID) {
			this.sex = IdcardUtil.getGenderByIdCard(info.getIdCard());
			this.birthday = IdcardUtil.getBirthDate(info.getIdCard());
		} else {
			this.sex = info.getSex();
			this.birthday = info.getBirthday();
		}
	}

	public Familyfiles(Familyfiles familyfiles) {
		this.id = familyfiles.getId();
		this.relationship = familyfiles.getRelationship();
		this.name = familyfiles.getName();
		this.idCard = AesEncryptUtil.encrypt(familyfiles.getIdCard());
		this.telephone = AesEncryptUtil.encrypt(familyfiles.getTelephone());
	}
}
