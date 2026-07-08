package com.zeroy.huamei.hospital.thirdParty.yifeng.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 益丰物流轨迹
 *
 * @author qyw
 */
@Data
@TableName("yf_express_detail_real_time")
public class YfExpressDetailRealTime {

    @TableId(type = IdType.AUTO)
    private Integer id;

    //益丰 - 三方返回订单编号
    private String thirdPartyId;

    //骑手姓名
    private String riderName;

    //骑手电话
    private String riderPhone;

    //状态：0-未发货；1-已发货；2-已退回；3-已送达
    private Integer status;

    //推送时间
    private Date operationTime;

    //同城公司
    private String intraCityCompany;

    //同城单号
    private String sameCityTrackingNumber;
}
