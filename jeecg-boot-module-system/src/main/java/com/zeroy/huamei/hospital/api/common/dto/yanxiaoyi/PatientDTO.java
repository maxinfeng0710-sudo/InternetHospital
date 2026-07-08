package com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi;

import com.alibaba.fastjson.JSON;
import lombok.Data;

/**
 * @author MXF
 * @date 2024/8/5
 */
@Data
public class PatientDTO {
    private String uid;
    private String firstName;
    private String lastName;
    private String mobile;
    private String gender;
    private String birthDate;
    private String relationship;
}
