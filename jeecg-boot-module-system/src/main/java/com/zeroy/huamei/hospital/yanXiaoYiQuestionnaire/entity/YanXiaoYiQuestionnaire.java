package com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.exam.OsdiExam;
import com.zeroy.huamei.hospital.yanXiaoYiSession.entity.YanXiaoYiSession;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author MXF
 * @date 2024/7/30
 */
@TableName("yanxiaoyi_questionnaire")
@Data
public class YanXiaoYiQuestionnaire {
    @TableId
    private String id;
    private String personId;
    private String uId;
    private String type;
    private String questionnaireType;
    private Integer score;
    private Integer status;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "create_time")
    private Date createTime;

    public YanXiaoYiQuestionnaire() {
    }

    public YanXiaoYiQuestionnaire(OsdiExam osdiExam,String personId,String uid){
        this.setPersonId(personId);
        this.setType("q");
        this.setStatus(0);
        this.setQuestionnaireType(osdiExam.getQuestionnaireType());
        this.setScore(osdiExam.getScore());
        this.setCreateTime(new Date());
        this.setUId(uid);
    }
}
