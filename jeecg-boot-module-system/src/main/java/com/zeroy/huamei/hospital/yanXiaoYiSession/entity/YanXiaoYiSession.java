package com.zeroy.huamei.hospital.yanXiaoYiSession.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.SessionDTO;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.entity.YanXiaoYiQuestionnaire;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author MXF
 * @date 2024/7/30
 */
@Data
@TableName("yanxiaoyi_session")
public class YanXiaoYiSession {
    @TableId
    private String id;
    /**唯一id*/
    private String uId;
    /**关联患者id*/
    private String personId;
    /**pdf链接*/
    private String pdfReportUrl;
    /**图片链接*/
    private String imgReportUrl;
    /**审核状态  0未审核  1已审核*/
    private Integer status;
    /**审核医师id*/
    private String doctorId;
    /**
     * 专家分析
     */
    @ApiModelProperty(value = "专家分析")
    private String expertAnalysis;
    /**
     * 指导建议
     */
    @ApiModelProperty(value = "指导建议")
    private String guidanceRecommendation;



    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "create_time")
    private Date createTime;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "update_time")
    private Date updateTime;


    @ApiModelProperty(value = "report_url")
    private String reportUrl;

    @ApiModelProperty(value = "img_repost_url")
    private String imgRepostUrl;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "audit_time")
    private Date auditTime;

    /**
     * 医生签名图片
     */
    @ApiModelProperty(value = "医生签名图片")
    @TableField(exist = false)
    private String seaImg;


    @ApiModelProperty(value = "图片base64编码")
    @TableField(exist = false)
    private String reportBase;

    public YanXiaoYiSession() {}


    public YanXiaoYiSession(SessionDTO dto,String personId) {
        this.setUId(dto.getUid());
        this.setPersonId(personId);
        this.setPdfReportUrl(dto.getPdfReportUrl());
        this.setImgReportUrl(dto.getImgReportUrl());
        this.setCreateTime(new Date());
        this.setStatus(0);
    }
}
