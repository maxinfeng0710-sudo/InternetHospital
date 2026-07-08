package com.zeroy.huamei.hospital.api.yifeng.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

//O2O推送物流消息
@Data
public class LogisticsInformationDTO extends BaseDTO {

    //渠道标识
    private String source;

    //益丰 - 三方返回订单编号
    private String thirdPartyId;

    //骑手姓名
    private String riderName;

    //骑手电话
    private String riderPhone;

    //同城状态：0-未发货；1-已发货；2-已退回；3-已送达
    private Integer status;

    //同城公司
    private String intraCityCompany;

    //同城单号
    private String sameCityTrackingNumber;

}
