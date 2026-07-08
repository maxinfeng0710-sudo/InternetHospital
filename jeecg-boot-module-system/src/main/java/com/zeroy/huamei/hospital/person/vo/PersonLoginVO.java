package com.zeroy.huamei.hospital.person.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.person.entity.Person;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class PersonLoginVO implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty(value = "姓名")
    private String name;
    @ApiModelProperty(value = "token")
    private String token;
    @ApiModelProperty(value = "手机号码")
    private String telephone;
    @ApiModelProperty(value = "微信ID")
    private String wechatId;
    @ApiModelProperty(value = "头像")
    private String avatar;

    public PersonLoginVO(){}

    public PersonLoginVO(Person person){
        this.id = person.getId();
        this.name = person.getName();
        this.telephone = person.getTelephoneDesEncrypt();
        this.wechatId = person.getWechatId();
        this.avatar = person.getAvatar();
    }
}
