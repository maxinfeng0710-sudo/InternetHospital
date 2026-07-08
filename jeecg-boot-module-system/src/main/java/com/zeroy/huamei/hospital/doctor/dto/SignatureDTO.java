package com.zeroy.huamei.hospital.doctor.dto;

import lombok.Data;

import java.util.List;

/**
 * 签名对象
 */
@Data
public class SignatureDTO {
    private String interrogationId;
    private List<Long> prescriptionIds;
    private Integer type;

    public static int TYPE_DOCTOR = 1;
    public static int TYPE_APPLY = 2;
    public static int TYPE_REAPPLY = 3;

}
