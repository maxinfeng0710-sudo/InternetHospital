package com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.exam;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.Data;

/**
 * @author MXF
 * @date 2024/8/5
 */

@Data
@JsonTypeName("q")
public class OsdiExam extends SelectedExam {
    private String questionnaireType;
    private int score;

    public OsdiExam(){
        this.setType("q");
    }
}
