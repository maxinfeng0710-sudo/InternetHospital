package com.zeroy.huamei.hospital.api.prescriptionCenter.dto;

import cn.hutool.core.util.IdcardUtil;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import lombok.Data;

@Data
public class UserDTO {
    private Integer No;
    private String Code;
    private String Name;
    // 0-其他；1-药师；2-医生；3-护士
    private Integer Type;
    // 0-未知；1-男；2-女
    private String Gender;
    // 科室代码
    private String DeptCode;
    // 姓名的拼⾳⾸拼
    private String Acronymy;
    // yyyy-MM-dd
    private String Birthdate;
    // 联系⽅式
    private String Telephone;
    // His内部员⼯代码，可与Code⼀致
    private String HISCode;
    // 非必填
    private String Title;
    // 非必填
    private String Country;
    // 非必填
    private String IDNumber;

    public UserDTO(){}

    public UserDTO(ZeroyUserinfo userinfo){
        this.Code = userinfo.getId().toString();
        this.Name = userinfo.getUserName();
        if (userinfo.getUserType() == ZeroyUserinfo.USER_TYPE_PHARMACIST || userinfo.getUserType() == ZeroyUserinfo.USER_TYPE_PHARMACIST_FOUR) {
            this.Type = 1;
        } else {
            this.Type = 2;
        }
        this.IDNumber = userinfo.getIdCardDesEncrypt();
        this.Gender = IdcardUtil.getGenderByIdCard(userinfo.getIdCardDesEncrypt()) == 1? "1" : "2";
        this.DeptCode = userinfo.getOrganizationId().toString();
        this.Birthdate = IdcardUtil.getBirth(userinfo.getIdCardDesEncrypt());
        this.Telephone = userinfo.getTelephoneDesEncrypt();
        this.HISCode = userinfo.getId().toString();
    }

}
