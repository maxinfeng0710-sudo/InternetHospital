package com.zeroy.huamei.hospital.thirdParty.yifeng.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("yf_shop")
public class YfShop {
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 药房ID
    private Long merchantId;

    // 药房名称
    private String merchantName;

    // 地址
    private String address;

    // 联系人
    private String mobileName;

    // 联系电话
    private String mobile;

    //药房管理ID
    private Long pharmacyId;

    // 经度
    private String lng;

    // 纬度
    private String lat;

    @TableField(exist = false)
    private String distanceKm;

    @TableField(exist = false)
    private String qualification;

    //状态 状态(0未导入 1上架 2下架)
    private Integer status;

    private Date createTime;

    public static int STATUS_0 = 0;

    public static int STATUS_1 = 1;

    public static int STATUS_2 = 2;
}
