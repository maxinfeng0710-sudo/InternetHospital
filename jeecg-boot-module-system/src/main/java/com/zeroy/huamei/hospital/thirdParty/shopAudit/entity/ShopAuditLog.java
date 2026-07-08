package com.zeroy.huamei.hospital.thirdParty.shopAudit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 *
 *
 * @author qyw
 */
@Data
@TableName("shop_audit_log")
public class ShopAuditLog {

    @TableId(type = IdType.AUTO)
    private Integer id;

    //关联
    private Integer ShopAuditId;

    /**
     * 审核人
     */
    private String auditName;

    /**
     * 审核时间
     * 审核人员完成审核的时间（创建时可为空，审核后更新）
     */
    private Date auditTime;

    /**
     * 审核拒绝原因
     * 审核拒绝时填写的具体原因（审核通过时可为空）
     */
    private String rejectReason;


    /**
     * 上传状态 1 上传 2 提交
     */
    private Integer uploadType;


    /**
     * 更新时间
     * 记录数据最后更新时间（自动填充）
     */
    private Date updateTime;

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

    //批次
    private String batchNumber;


    /**
     * 上传状态：上传
     */
    public static final int UPLOAD_STATUS_UPLOADED = 1;

    /**
     * 上传状态：提交
     */
    public static final int UPLOAD_STATUS_SUBMITTED = 2;
}
