package com.zeroy.huamei.hospital.doctor.query;

import lombok.Data;

import java.util.List;

@Data
public class IcdQuery {
    private String search;
    private Long quoteInterrogationId;
    private List<String> disease;
}
