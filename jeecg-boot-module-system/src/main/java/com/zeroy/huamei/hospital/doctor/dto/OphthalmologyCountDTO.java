package com.zeroy.huamei.hospital.doctor.dto;

import lombok.Data;

/**
 * @author MXF
 * @date 2024/8/6
 * 医生端眼科数量
 */
@Data
public class OphthalmologyCountDTO {
    /**待审核*/
    private Integer pendingReview;
    /**已审核*/
    private Integer reviewed;
}
