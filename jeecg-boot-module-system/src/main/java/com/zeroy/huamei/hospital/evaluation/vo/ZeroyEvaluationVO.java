package com.zeroy.huamei.hospital.evaluation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.evaluation.entity.ZeroyEvaluation;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class ZeroyEvaluationVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer satisfaction;
	// 评价内容
    private String evaluation;
	// 创建时间
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String patientName;
    private Integer patientAge;
    private String patientSex;

    public ZeroyEvaluationVO(){}

    public ZeroyEvaluationVO(ZeroyEvaluation evaluation){
        this.satisfaction = evaluation.getSatisfaction();
        this.evaluation = evaluation.getEvaluation();
        this.createTime = evaluation.getCreateTime();
    }

}
