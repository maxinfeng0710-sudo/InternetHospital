package com.zeroy.huamei.hospital.hhzk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/14
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("hhzk_user")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="hhzt_user对象", description="浩瀚众康官网")
public class HhzkUser implements Serializable {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "用户id")
    private Integer id;
    @ApiModelProperty(value = "用户名")
    private String username;
    @ApiModelProperty(value = "密码")
    private String password;
    @ApiModelProperty(value = "密码盐")
    private String salt;
    @ApiModelProperty(value = "用户账号申请状态0:待审核,1:已通过审核,2:拒绝用户注册")
    private  Integer state;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "created_time")
    private Date createdTime;
    /*数据库不存在的字段，忽略映射*/
    @TableField(exist = false)
    private String code;

    @ApiModelProperty(value = "药品权限 0:未开权限,1:已开权限")
    private  Integer drugPermissions;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "密码修改日期")
    private Date updatePassDate;

    public static final int STATE_WAITING = 0;
    public static final int STATE_PASS = 1;
    public static final int STATE_REJECT = 2;
}
