package com.zeroy.huamei.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 微保关键词。用于微保商城展示类目
 *
 * @author lty
 */
@Data
@TableName("weibao_keyword")
public class WeibaoKeyword {

    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 关键词
     */
    private String word;
    /**
     * 创建时间
     */
    private Date createTime;


}
