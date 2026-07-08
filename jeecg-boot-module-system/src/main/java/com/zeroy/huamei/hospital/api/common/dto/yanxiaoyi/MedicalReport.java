package com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

/**
 * @author MXF
 * @date 2024/8/5
 */
@Data
public class MedicalReport extends BaseDTO {

    private PatientDTO patient;

    private SessionDTO session;

}
