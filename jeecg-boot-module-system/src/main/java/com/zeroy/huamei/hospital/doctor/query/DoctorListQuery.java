package com.zeroy.huamei.hospital.doctor.query;

import lombok.Data;

@Data
public class DoctorListQuery {
    private Long hospitalId;
    private Long departmentId;
    private Integer serviceType;
    private String doctorTitle;
    private Integer page;
    private Integer pageSize;
    private String sortBy;
}
