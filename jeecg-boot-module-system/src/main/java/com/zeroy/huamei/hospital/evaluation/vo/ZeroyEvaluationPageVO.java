package com.zeroy.huamei.hospital.evaluation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class ZeroyEvaluationPageVO implements Serializable {
    private static final long serialVersionUID = 1L;

    // 创建时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String patientName;

    private String doctorName;

    private Integer satisfaction;

    // 评价内容
    private String evaluation;
}
