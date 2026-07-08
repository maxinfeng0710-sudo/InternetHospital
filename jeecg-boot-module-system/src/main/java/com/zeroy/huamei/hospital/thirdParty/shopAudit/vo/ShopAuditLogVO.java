package com.zeroy.huamei.hospital.thirdParty.shopAudit.vo;

import lombok.Data;

import java.util.Date;

/**
 * @author qyw
 * 后台管理平台——福寿享和仟佰岁处方页面列表查询使用
 */
@Data
public class ShopAuditLogVO {

    /**
     * 审核拒绝原因
     * 审核拒绝时填写的具体原因（审核通过时可为空）
     */
    private String rejectReason;


    /**
     * 上传人
     */
    private String uploadTypeName;

    /**
     * 上传人
     */
    private String uploadName;


    /**
     * 上传时间
     * 记录数据最后更新时间（自动填充）
     */
    private Date updateTime;


    /**
     * 审核人
     */
    private String auditTypeName;

    /**
     * 审核人
     */
    private String auditName;


    /**
     * 审核时间
     * 记录数据最后更新时间（自动填充）
     */
    private Date auditTime;


    /**
     * 审核状态
     * 0-待审核；1-审核通过；2-审核拒绝；3-审核中 4-待更新（可根据业务需求调整枚举值）
     */
    private Integer auditStatus;


    /**
     * 资质文件url
     * 存储药房提交的资质材料（如营业执照、药品经营许可证等），以JSON格式存储便于扩展
     * 若需单独存储文件路径，可改为String类型存储URL或文件ID
     */
    private String qualification;


    /**
     * 资质文件url
     * 存储药房提交的资质材料（如营业执照、药品经营许可证等），以JSON格式存储便于扩展
     * 若需单独存储文件路径，可改为String类型存储URL或文件ID
     */
    private String qualificationName;


}
