package com.zeroy.huamei.hospital.hhzk.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/17
 */
@Data
public class HhzkUserVo implements Serializable {
    @ApiModelProperty(value = "用户名")
    private String username;
    @ApiModelProperty(value = "密码")
    private String password;
    @ApiModelProperty(value = "图片验证码")
    /*数据库不存在的字段，忽略映射*/
    @TableField(exist = false)
    private String code;
    @ApiModelProperty(value = "redisKey验证码")
    /*数据库不存在的字段，忽略映射*/
    @TableField(exist = false)
    private String sixCode;
}
