package com.zeroy.huamei.hospital.familyfiles.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class FamilyfilesAddDTO implements Serializable {
    private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "关系")
	private String relationship;
	@ApiModelProperty(value = "姓名")
	private String name;
	@ApiModelProperty(value = "身份证号")
	private String idCard;
	@ApiModelProperty(value = "手机号")
	private String telephone;

	@ApiModelProperty(value = "监护人身份证号")
	private String supervisionIdCard;
	@ApiModelProperty(value = "监护人姓名")
	private String supervisionName;
	@ApiModelProperty(value = "监护人手机号")
	private String supervisionPhone;

	/** 综合业务系统用户ID **/
	private String businessUserId;

	/** 是否来自业务系统 **/
	private Boolean isFromBusiness;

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
}
