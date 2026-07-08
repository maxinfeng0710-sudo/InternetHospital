package com.zeroy.huamei.hospital.codex.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 药品关联文件对象
 * @Author: lty
 * @Date: 2023-07-28
 */
@Data
@TableName("zeroy_codex_base_file")
@ApiModel(value = "zeroy_codex_base_file对象", description = "药品关联文件对象")
public class CodexBaseFile implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer id;

    /**
     * 药品基础表ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long baseId;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 1-头图；2-详情图；3-商户
     */
    private Integer type;

    public static final int TYPE_TITLE = 1;
    public static final int TYPE_DETAIL = 2;
    public static final int TYPE_SHOP = 3;

    public CodexBaseFile(){}

    public CodexBaseFile(Long baseId, String filePath, Integer type){
        this.baseId = baseId;
        this.filePath = filePath;
        this.type = type;
    }

}
