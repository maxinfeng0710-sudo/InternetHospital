package com.zeroy.huamei.hospital.rpc.jiuzt.dto;

import lombok.Data;

/**
 * 保存处方返回对象
 * @author lty
 */
@Data
public class PrescriptionDTO {
    /**
     * 处方中心处方号（内部处方号）
     */
    private String jztClaimNo;
    /**
     * 用药人Id
     */
    private Integer patientId;
    /**
     * 处方中心URL地址(内部处方URL地址)
     */
    private String prescriptionImageUrl;
    /**
     * 原始处方号（三方处方号）
     */
    private String prescriptionNo;
}
