package com.zeroy.huamei.hospital.doctor.dto;

import lombok.Data;

@Data
public class LeftDoctorDto {

    /**证件类型 1-身份证，3-护照（当做外籍护照使用），4-回乡证5-台胞证，6-警官证，7-士兵证，8-外籍护照（作废），9-港澳居民居住证，10-台湾居民居住证，11-外国人永久居留身份证，101-出生证*/
    private Integer idCardType;

    /**用户证件号 AES加密，*/
    private String idCardNo;


    /**性别 1男、2女*/
    private Integer sex;
}
