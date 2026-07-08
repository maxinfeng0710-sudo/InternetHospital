package com.zeroy.huamei.hospital.codex.query;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CalcPriceQuery {
    private BigDecimal price;
    private BigDecimal count;
}
