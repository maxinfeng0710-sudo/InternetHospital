package com.zeroy.huamei.hospital.evaluation.vo;

import lombok.Data;
import java.io.Serializable;

@Data
public class ZeroySatisfactionCountVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**总评价数量*/
    private Integer totalEvaluations;

    /**综合星级*/
    private Integer averageSatisfaction;

    /**3星以下评价数量（不含3星）*/
    private Integer below3Stars;
}
