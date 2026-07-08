package com.zeroy.huamei.hospital.address.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class RegionalTableVO implements Serializable {

    private static final long serialVersionUID = 1L;

    //省编码
    private String provinceCode;
    //省名称
    private String provinceName;
    //市编码
    private String cityCode;
    //市名称
    private String cityName;
    //区/县编码
    private String districtCode;
    //区/县名称
    private String districtName;

}
