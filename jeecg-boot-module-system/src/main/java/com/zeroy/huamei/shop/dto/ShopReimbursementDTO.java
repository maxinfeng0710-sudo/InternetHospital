package com.zeroy.huamei.shop.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopReimbursementDTO {
    private String id;
    private BigDecimal reimbursementAmount;
}
