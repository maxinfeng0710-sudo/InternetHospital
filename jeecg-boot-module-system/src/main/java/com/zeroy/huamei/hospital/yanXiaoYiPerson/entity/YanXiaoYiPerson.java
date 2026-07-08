package com.zeroy.huamei.hospital.yanXiaoYiPerson.entity;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.PatientDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author MXF
 * @date 2024/7/30
 */
@Data
@TableName("yanxiaoyi_person")
public class YanXiaoYiPerson {
    @TableId
    private String id;

    @TableField(value = "u_id")
    private String uId;
    /**
     * 姓
     */
    private String firstName;
    /**
     * 名字
     */
    private String lastName;
    private String mobile;
    private String gender;
    /**
     * 审核状态  0未审核  1已审核
     */
    private Integer status;
    /**
     * 是否是除本人之外的就诊人
     */
    private String relationship;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private Date birthDate;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "create_time")
    private Date createTime;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "update_time")
    private Date updateTime;


    public YanXiaoYiPerson(){}

    public YanXiaoYiPerson(PatientDTO dto){
        this.setUId(dto.getUid());
        this.setFirstName(dto.getFirstName());
        this.setLastName(dto.getLastName());
        this.setMobile(dto.getMobile());
        this.setGender("Male".equals(dto.getGender()) ? "男":"女");
        this.setBirthDate(DateUtil.parseDate(dto.getBirthDate()));
        this.setCreateTime(new Date());
        this.setStatus(0);
        switch (dto.getRelationship()){
            case "oneself":
                this.setRelationship("本人");
                break;
            case "father":
                this.setRelationship("父亲");
                break;
            case "mother":
                this.setRelationship("母亲");
                break;
            case "spouse":
                this.setRelationship("夫妻");
                break;
            case "children":
                this.setRelationship("子女");
                break;
            default:
                this.setRelationship("其他");
        }

    }
}
