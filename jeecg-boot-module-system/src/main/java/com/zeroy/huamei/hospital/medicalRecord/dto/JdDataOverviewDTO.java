package com.zeroy.huamei.hospital.medicalRecord.dto;

import lombok.Data;

/**
 * @author MXF
 * @date 2025/6/18
 */
@Data
public class JdDataOverviewDTO {
    /**
     * 接诊超时率
     */
    private String outpatientTimeoutTate;
    /**
     * 全流程超时率
     */
    private String fullProcessTimeoutRate;
    /**
     * 拒单率
     */
    private String refusalRate;
}
