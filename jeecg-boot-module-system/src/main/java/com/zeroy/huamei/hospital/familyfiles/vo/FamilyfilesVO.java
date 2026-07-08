package com.zeroy.huamei.hospital.familyfiles.vo;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import lombok.Data;
import org.jeecg.common.util.encryption.AesEncryptUtil;

@Data
public class FamilyfilesVO extends Familyfiles {
	private Integer age;
	private String ageStatus;

	public FamilyfilesVO(){}

	public FamilyfilesVO(Familyfiles family){
		this.setId(family.getId());
		this.setCreateTime(family.getCreateTime());
		this.setPersonId(family.getPersonId());
		this.setName(family.getName());
		this.setTelephone(StrUtil.isBlank(family.getTelephone()) ? "" : AesEncryptUtil.desEncrypt(family.getTelephone()));
		this.setTelephone(StrUtil.isBlank(this.getTelephone()) ? "" : StrUtil.hide(this.getTelephone(), 3, this.getTelephone().length() - 4));
		this.setHeight(family.getHeight());
		this.setWeight(family.getWeight());
		this.setMaritalStatus(family.getMaritalStatus());
		this.setBloodType(family.getBloodType());
		this.setAllergyHistory(family.getAllergyHistory());
		this.setFamilyHistory(family.getFamilyHistory());
		this.setHistoryMedical(family.getHistoryMedical());
		this.setHabit(family.getHabit());
		this.setRelationship(family.getRelationship());
		this.setIdCard(AesEncryptUtil.desEncrypt(family.getIdCard()));
		this.setIdCardType(family.getIdCardType());
		this.setBirthday(family.getBirthday());
		if (family.getBirthday() != null) {
			this.age = DateUtil.ageOfNow(family.getBirthday());
			if(this.age <= 18 &&  StrUtil.isBlank(this.getSupervisionIdCard())) { //小于18 无监护人
				this.ageStatus = "0";
			}else if(this.age  <= 18 && StrUtil.isNotBlank(this.getSupervisionIdCard())) { //小于18 有监护人
				this.ageStatus = "2";
			}else {
				this.ageStatus = "1";
			}
		} else if (this.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID){
			if (IdcardUtil.isValidCard(this.getIdCard())) {
				this.age = IdcardUtil.getAgeByIdCard(this.getIdCard());
				if(this.age <= 18 &&  StrUtil.isBlank(this.getSupervisionIdCard())) { //小于18 无监护人
					this.ageStatus = "0";
				}else if(this.age  <= 18 && StrUtil.isNotBlank(this.getSupervisionIdCard())) { //小于18 有监护人
					this.ageStatus = "2";
				}else {
					this.ageStatus = "1";
				}
			}
		}

		this.setIdCard(StrUtil.isBlank(family.getTelephone()) ? "" :StrUtil.hide(this.getIdCard(), 1, this.getIdCard().length() - 1));
		if (family.getSex() != null) {
			this.setSex(family.getSex());
		} else if (this.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID){
			if (IdcardUtil.isValidCard(this.getIdCard())) {
				this.setSex(IdcardUtil.getGenderByIdCard(this.getIdCard()));
			}
		}
		this.setIdCardFront(family.getIdCardFront());
		this.setIdCardBack(family.getIdCardBack());
		this.setSupervisionName(family.getSupervisionName());
		this.setSupervisionIdCard(family.getSupervisionIdCard());
		this.setSupervisionPhone(family.getSupervisionPhone());
		this.setNationId(family.getNationId());
		this.setBusinessPatientId(family.getBusinessPatientId());
		this.setBusinessUserId(family.getBusinessUserId());
		this.setYanxiaoyiUid(family.getYanxiaoyiUid());
	}


	public FamilyfilesVO(Familyfiles family,String type){
		this.setId(family.getId());
		this.setCreateTime(family.getCreateTime());
		this.setPersonId(family.getPersonId());
		this.setName(family.getName());
		String encryptedTel = AesEncryptUtil.desEncrypt(family.getTelephone());
		if (encryptedTel != null && encryptedTel.length() == 11) {
			this.setTelephone(encryptedTel);
		} else {
			this.setTelephone(family.getPatientTelephone());
		}
		this.setHeight(family.getHeight());
		this.setWeight(family.getWeight());
		this.setMaritalStatus(family.getMaritalStatus());
		this.setBloodType(family.getBloodType());
		this.setAllergyHistory(family.getAllergyHistory());
		this.setFamilyHistory(family.getFamilyHistory());
		this.setHistoryMedical(family.getHistoryMedical());
		this.setHabit(family.getHabit());
		this.setRelationship(family.getRelationship());
		this.setIdCard(AesEncryptUtil.desEncrypt(family.getIdCard()));
		this.setIdCardType(family.getIdCardType());
		if (family.getBirthday() != null) {
			this.age = DateUtil.ageOfNow(family.getBirthday());
		} else if (this.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID){
			if (IdcardUtil.isValidCard(this.getIdCard())) {
				this.age = IdcardUtil.getAgeByIdCard(this.getIdCard());
			}
		}
		if (family.getSex() != null) {
			this.setSex(family.getSex());
		} else if (this.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID){
			if (IdcardUtil.isValidCard(this.getIdCard())) {
				this.setSex(IdcardUtil.getGenderByIdCard(this.getIdCard()));
			}
		}

		this.setIdCard(StrUtil.isBlank(this.getIdCard()) ? "" : StrUtil.hide(this.getIdCard(), 1, this.getIdCard().length() - 1));
		this.setIdCardFront(family.getIdCardFront());
		this.setIdCardBack(family.getIdCardBack());
		this.setSupervisionName(family.getSupervisionName());
		this.setSupervisionIdCard(family.getSupervisionIdCard());
		this.setSupervisionPhone(family.getSupervisionPhone());
		this.setNationId(family.getNationId());
		this.setBusinessPatientId(family.getBusinessPatientId());
		this.setBusinessUserId(family.getBusinessUserId());
	}

}
