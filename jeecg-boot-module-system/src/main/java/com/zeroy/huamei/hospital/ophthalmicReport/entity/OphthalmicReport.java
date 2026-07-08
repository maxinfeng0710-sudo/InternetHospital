package com.zeroy.huamei.hospital.ophthalmicReport.entity;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.yanXiaoYiSession.entity.YanXiaoYiSession;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.entity.YanXiaoYiPerson;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author MXF
 * @date 2024/7/8
 */
@Data
@TableName("ophthalmic_report")
public class OphthalmicReport implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 主键
     */
    @ApiModelProperty(value = "ID")
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 关联用户id
     */
    @ApiModelProperty(value = "关联用户id")
    private String personId;
    /**
     * 姓名
     */
    @Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private String name;

    /**
     * 年龄
     */
    @Excel(name = "年龄", width = 15)
    @ApiModelProperty(value = "年龄")
    private Integer age;
    /**
     * 性别 字符串
     */
    @Excel(name = "性别", width = 15)
    @ApiModelProperty(value = "性别")
    private String sex;

    /**
     * 手机号
     */
    @Excel(name = "手机号", width = 15)
    @ApiModelProperty(value = "手机号")
    private String mobile;

    /**
     * 专家分析
     */
    @Excel(name = "专家分析", width = 30)
    @ApiModelProperty(value = "专家分析")
    private String expertAnalysis;
    /**
     * 指导建议
     */
    @Excel(name = "指导建议", width =30)
    @ApiModelProperty(value = "指导建议")
    private String guidanceRecommendation;
    /**
     * 医师签名URL
     */
    private String seaImg;
    /**
     * 完整版报告URL
     */
    private String report;
    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;

    /**
     * 报告时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "报告时间")
    private Date reportTime;

    /**
     * 起始时间
     */
    @TableField(exist = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date openingDateBegin;

    /**
     * 结束时间
     */
    @TableField(exist = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date openingDateEnd;



    public OphthalmicReport(){}

    public OphthalmicReport(YanXiaoYiPerson user, YanXiaoYiSession session){
        this.setPersonId(user.getId());
        this.setName(user.getFirstName() + user.getLastName());
        this.setAge(DateUtil.ageOfNow(user.getBirthDate()));
        this.setSex(user.getGender());
        this.setMobile(user.getMobile());
        this.setExpertAnalysis(session.getExpertAnalysis());
        this.setGuidanceRecommendation(session.getGuidanceRecommendation());
        this.setSeaImg(session.getSeaImg());
        this.setReport(session.getImgRepostUrl());
        this.setCreateTime(user.getCreateTime());
        this.setReportTime(user.getCreateTime());
    }
}
