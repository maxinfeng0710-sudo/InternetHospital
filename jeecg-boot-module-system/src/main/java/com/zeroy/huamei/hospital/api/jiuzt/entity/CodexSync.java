package com.zeroy.huamei.hospital.api.jiuzt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.api.jiuzt.dto.StandardProInfo;
import com.zeroy.huamei.hospital.codex.excel.CodexJiuztSyncExcel;
import lombok.Data;

import java.util.Date;

/**
 * 标品同步类
 *
 * @author lty
 */
@Data
@TableName("codex_sync")
public class CodexSync {


    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 渠道服务编码
     */
    private String channelCode;
    /**
     * 标品code
     */
    private String code;
    /**
     * 3:标品资料更新；4:店铺商品上架；5:店铺商品下架
     */
    private Integer type;
    /**
     * 更新时间
     */
    private Date updateTime;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 是否成功
     */
    private Boolean isSuccess;
    /**
     * 重试次数
     */
    private Integer retryTimes;

    public CodexSync(){}

    public CodexSync(StandardProInfo dto){
        this.channelCode = dto.getChannelCode();
        this.code = dto.getCode();
        this.type = dto.getType();
        this.updateTime = new Date(dto.getUpdateTime());
        this.createTime = new Date();
        this.isSuccess = false;
        this.retryTimes = 0;
    }

    public CodexSync(CodexJiuztSyncExcel sync){
        this.channelCode = sync.getChannelCode();
        this.code = sync.getCode();
        this.type = sync.getType();
        this.updateTime = new Date(sync.getUpdateTime());
        this.createTime = new Date();
        this.isSuccess = false;
        this.retryTimes = 0;
    }

    public static final Integer TYPE_UPDATE = 3;
    //public static final Integer TYPE_ADD = 2;
    public static final Integer TYPE_ON = 4;
    public static final Integer TYPE_OFF = 5;

}
