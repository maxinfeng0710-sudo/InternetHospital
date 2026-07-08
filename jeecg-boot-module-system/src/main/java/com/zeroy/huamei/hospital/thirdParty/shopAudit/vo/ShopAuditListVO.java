package com.zeroy.huamei.hospital.thirdParty.shopAudit.vo;

import com.zeroy.huamei.hospital.thirdParty.shopAudit.entity.ShopAuditLog;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * @author qyw
 * 后台管理平台——福寿享和仟佰岁处方页面列表查询使用
 */
@Data
public class ShopAuditListVO {

    /**
     * 审批表ID
     */
    private String id;

    /**
     * 药房ID
     * 关联药房表（如weibao_shop、yf_shop等）的主键，标识待审批的药房
     */
    private String pharmacyId;

    /**
     * 审核时间
     * 审核人员完成审核的时间（创建时可为空，审核后更新）
     */
    private Date auditTime;

    /**
     * 审核状态
     * 0-待审核；1-审核通过；2-审核拒绝；3-审核中 ; 4-待更新（可根据业务需求调整枚举值）
     */
    private Integer auditStatus;

    /**
     * 资质文件url
     * 存储药房提交的资质材料（如营业执照、药品经营许可证等），以JSON格式存储便于扩展
     * 若需单独存储文件路径，可改为String类型存储URL或文件ID
     */
    private String qualification;

    /**
     * 审核拒绝原因
     * 审核拒绝时填写的具体原因（审核通过时可为空）
     */
    private String rejectReason;


    /**
     * 更新时间
     * 记录数据最后更新时间（自动填充）
     */
    private Date updateTime;

    /**
     * 药房拼接ID
     */
    private String shopId;

    /**
     * 药房来源
     */
    private Integer source;

    /**
     * 子药房
     */
    private String name;

    /**
     * 日志
     */
    private List<ShopAuditLogVO> shopAuditLogVoList;


    /**
     * 日志-待审核 -展示上传
     */
    private ShopAuditLog shopAuditLogUploaded;


    //批次
    private String batchNumber;

}
