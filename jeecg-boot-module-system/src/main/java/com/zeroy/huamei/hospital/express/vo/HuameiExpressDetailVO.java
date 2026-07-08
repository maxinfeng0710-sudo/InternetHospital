package com.zeroy.huamei.hospital.express.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionUpdateVO;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpressDetail;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class HuameiExpressDetailVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long expressId;
    // 路由 省，长度1-20
    private String routeProvinceName;
    // 路由 市，长度1-20
    private String routeCityName;
    // 节点描述，长度1-100
    private String operationRemark;
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    // 操作时间，格式：yyyy-MM-dd HH:mm:ss，字段长度：18
    private Date operationTime;
    // 京东物流运单号，长度1-50
    private String waybillCode;

    public HuameiExpressDetailVO(){}

    public HuameiExpressDetailVO(HuameiExpressDetail huameiExpressDetail){
        this.routeProvinceName = huameiExpressDetail.getRouteProvinceName();
        this.routeCityName = huameiExpressDetail.getRouteCityName();
        this.operationRemark = huameiExpressDetail.getOperationRemark();
        this.operationTime = huameiExpressDetail.getOperationTime();
        this.waybillCode = huameiExpressDetail.getWaybillCode();
    }

    public HuameiExpressDetailVO(WeibaoExpressDetail huameiExpressDetail){
        this.operationRemark = huameiExpressDetail.getOperationRemark();
        this.operationTime = huameiExpressDetail.getOperationTime();
        this.waybillCode = huameiExpressDetail.getDeliveryExpressNbr();
    }
}
