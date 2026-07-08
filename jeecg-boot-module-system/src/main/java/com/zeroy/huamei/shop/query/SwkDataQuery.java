package com.zeroy.huamei.shop.query;

import com.zeroy.huamei.common.BaseQuery;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author MXF
 * @date 2025/11/21
 */
@Data
public class SwkDataQuery extends BaseQuery {
//    病历开具时间
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date medicalRecordIssueTimeStart;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date medicalRecordIssueTimeEnd;

//    订单状态
    private Integer orderState;
//    收货人
    private String consignee;


    private String ids;

}
