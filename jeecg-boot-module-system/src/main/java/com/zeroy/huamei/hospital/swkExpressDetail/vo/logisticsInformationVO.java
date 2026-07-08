package com.zeroy.huamei.hospital.swkExpressDetail.vo;

import lombok.Data;

/**
 * @author MXF
 * @date 2025/12/4
 */
@Data
public class logisticsInformationVO {
    /**
     * 快递公司
     */
    private String courierCompany;

    /**
     * 单号
     */
    private String trackingNumber;
}
