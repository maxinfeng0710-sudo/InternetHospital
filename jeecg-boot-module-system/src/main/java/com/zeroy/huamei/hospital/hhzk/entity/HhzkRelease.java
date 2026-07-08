package com.zeroy.huamei.hospital.hhzk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/17
 */
@Data
@TableName("hhzk_release")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="hhzk_release对象", description="浩瀚众康官网上传表")
public class HhzkRelease {
    @TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "文章id")
    private Integer id;
    @ApiModelProperty(value = "文章标题")
    private String contentTitle;
    @ApiModelProperty(value = "联系人")
    private String contacts;
    @ApiModelProperty(value = "联系电话")
    private String telephone;
    @ApiModelProperty(value = "需求描述")
    private String content;
    @ApiModelProperty(value = "消息类型 有供应信息和求购信息两种")
    @TableField(value = "type")
    private String type;
    @ApiModelProperty(value = "图片路径")
    private String picture;
}
