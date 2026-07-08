package com.zeroy.huamei.hospital.doctor.entity;

import lombok.Data;

import java.util.List;

@Data
public class SubmitCase {
	private String interrogationId;
	private List<Long> prescriptionIds;
}
