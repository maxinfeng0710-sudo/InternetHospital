package com.zeroy.huamei.hospital.patient.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

@Data
public class MyHealthVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long interrogationId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long jiuztPrescriptionId;
    private Date interrogationTime;
    private String doctorName;
    private String organizationName;
    private String type;
    private String prescriptionNumber;
    private Integer mStatus;
    private Integer interrogationState;
}
