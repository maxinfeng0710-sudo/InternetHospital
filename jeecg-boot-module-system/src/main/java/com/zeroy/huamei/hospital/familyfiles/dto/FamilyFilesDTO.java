package com.zeroy.huamei.hospital.familyfiles.dto;

import cn.hutool.core.util.IdcardUtil;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.common.DESUtil;
import lombok.Data;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Data
public class FamilyFilesDTO {
    // 综合业务系统客户ID
    private String userId;
    // 综合业务系统客户手机号
    private String phone;
    // 时间戳
    private Long timestamp;
    // 时间戳签名
    private String sign;
    // 患者姓名
    private String name;
    // 生日
    private Date birthday;
    // 性别
    private Integer sex;
    // 关系
    private Integer relationShip;

    private static Map<String, Integer> relationMap;
    private static Map<Integer, Integer> sexMap;

    static {
        // 互联网医院关系为key；业务系统关系为value
        relationMap = new HashMap<>();
        relationMap.put("本人", 1);
        relationMap.put("父亲", 2);
        relationMap.put("母亲", 2);
        relationMap.put("夫妻", 3);
        relationMap.put("子女", 4);
        relationMap.put("其他", 6);

        sexMap = new HashMap<>();
        sexMap.put(1, 1);
        sexMap.put(0, 2);
    }

    public FamilyFilesDTO(){}

    public FamilyFilesDTO(FamilyfilesAddDTO info, String phone) {
        this.userId = info.getBusinessUserId();
        this.phone = phone;
        this.name = info.getName();
        this.birthday = IdcardUtil.getBirthDate(info.getIdCard());
        this.sex = sexMap.get(IdcardUtil.getGenderByIdCard(info.getIdCard()));
        this.relationShip = relationMap.get(info.getRelationship());
        this.timestamp = System.currentTimeMillis();
        this.sign = DESUtil.encrypt(this.timestamp.toString());
    }

    public String toJSONString() {
        return JSONObject.toJSONString(this);
    }
}
