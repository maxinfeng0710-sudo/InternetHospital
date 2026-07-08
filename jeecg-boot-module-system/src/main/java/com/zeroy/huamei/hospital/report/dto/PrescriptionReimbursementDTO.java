package com.zeroy.huamei.hospital.report.dto;

import com.zeroy.huamei.shop.dto.ShopReimbursementDTO;
import lombok.Data;

import java.util.List;

@Data
public class PrescriptionReimbursementDTO {
    private Long id;
    private List<ShopReimbursementDTO> prescription;
}
