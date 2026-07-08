package com.zeroy.huamei.hospital.address.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;

@Data
public class PersonAddressVO implements Serializable {
    private static final long serialVersionUID = 1L;

	// 地区
    @JsonIgnore
    private String location;

	// 收件人
    private String recipient;

	// 具体地址
    @JsonIgnore
    private String houseNumber;

	// 电话
    private String phone;

    private String fullAddress;

    public void setLocation(String location){
        this.location = location;
        this.fullAddress = this.location + this.houseNumber;
    }

    public void setHouseNumber(String houseNumber){
        this.houseNumber = houseNumber;
        this.fullAddress = this.location + this.houseNumber;
    }
}
