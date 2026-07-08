package com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.exam;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.Data;

/**
 * @author MXF
 * @date 2024/8/5
 */

@Data
@JsonTypeName("osp")
public class OspExam extends SelectedExam {
    private ExamData data;

    private OspExam(){
        this.setType("osp");
    }
}
