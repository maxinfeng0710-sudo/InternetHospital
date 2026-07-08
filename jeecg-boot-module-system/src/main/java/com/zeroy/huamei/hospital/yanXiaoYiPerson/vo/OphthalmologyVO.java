package com.zeroy.huamei.hospital.yanXiaoYiPerson.vo;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.entity.YanXiaoYiPerson;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author MXF
 * @date 2024/8/6
 */
@Data
public class OphthalmologyVO {
    private String sessionId;
    private String name;
    private String gender;
    private Integer age;
    private Integer status;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "createTime")
    private Date createTime;


    public OphthalmologyVO() {
    }

    public OphthalmologyVO(YanXiaoYiPerson user, String sessionId, Integer status,Date createTime,String name) {
        this.setSessionId(sessionId);
        this.setName(name);
        this.setGender(user.getGender());
        this.setAge(DateUtil.ageOfNow(user.getBirthDate()));
        this.setCreateTime(createTime);
        this.setStatus(status);
    }

    public OphthalmologyVO(YanXiaoYiPerson user, String sessionId, Integer status) {
        this.setSessionId(sessionId);
        this.setName(user.getFirstName() + user.getLastName());
        this.setGender(user.getGender());
        this.setAge(DateUtil.ageOfNow(user.getBirthDate()));
        this.setCreateTime(user.getCreateTime());
        this.setStatus(status);
    }
}
