package com.zeroy.huamei.hospital.patient.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.AnswerInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
@TableName("quick_questions")
public class QuickQuestionVO {

    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty(value = "问题内容")
    private String question;
    @ApiModelProperty(value = "图片")
    private String photo;
    @ApiModelProperty(value = "查看次数")
    private Integer lookNumber;
    @ApiModelProperty(value = "患者ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long personId;
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createTime;
    // 患者头像
    private String patientAvatar;
    // 患者姓名
    private String patientName;

    private List<AnswerInfo> answers;

}
