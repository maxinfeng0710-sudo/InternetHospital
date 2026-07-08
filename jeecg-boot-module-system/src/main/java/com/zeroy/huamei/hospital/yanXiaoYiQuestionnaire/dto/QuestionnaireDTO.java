package com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.dto;

import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.vo.QuestionnaireVo;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author MXF
 * @date 2024/8/9
 */
@Data
public class QuestionnaireDTO {
    private String personId;
    private String uId;
    private String name;

    private List<QuestionnaireVo> questionnaireVoList;

    public QuestionnaireDTO(){
        questionnaireVoList = new ArrayList<>();
    }
}
