package com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.exam.SelectedExam;
import lombok.Data;

import java.util.List;


/**
 * @author MXF
 * @date 2024/8/5
 */
@Data
public class SessionDTO {
    private String uid;
    private String pdfReportUrl;
    private String imgReportUrl;
    private String timestamp;

    @JsonProperty("selectedExams")
    private List<SelectedExam> selectedExams;

}
