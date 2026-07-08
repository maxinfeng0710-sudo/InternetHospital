package com.zeroy.huamei.hospital.express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.api.jingDong.dto.JDTranceDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Data
@TableName("huamei_express_detail")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="huamei_express_detail对象", description="华美物流信息")
public class HuameiExpressDetail implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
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
    // 机构编码，操作该全程跟踪的站点ID，长度1-10
    private String operateSiteId;
    // 商家订单号，长度1-50
    private String orderId;
    // 节点名称，长度1-20
    private String operationTitle;
    // 路由 区，长度1-20
    private String routeDistrictName;
    // 一级分类名称，长度1-20
    private String categoryName;
    // 路由详细地址；站点的地址，长度1-200
    private String routeAddress;
    // 京东物流运单号，长度1-50
    private String waybillCode;
    // 节点编码，长度1-10
    private String state;
    // 一级分类编码，长度1-10
    private Integer category;
    // 机构编码名称，长度1-50
    private String operateSite;

    public static Set<String> STATE_WAITING;
    public static Set<String> STATE_DISPENSING;
    public static Set<String> STATE_SEND_POST;
    static {
        STATE_WAITING = new HashSet<>();
        STATE_WAITING.add("200034");
        STATE_WAITING.add("200035");
        STATE_WAITING.add("200001");
        STATE_WAITING.add("200052");
        STATE_WAITING.add("200053");
        STATE_WAITING.add("200054");

        STATE_DISPENSING = new HashSet<>();
        STATE_DISPENSING.add("200075");
        STATE_DISPENSING.add("200076");
        STATE_DISPENSING.add("200077");
        STATE_DISPENSING.add("200017");
        STATE_DISPENSING.add("10032");
        STATE_DISPENSING.add("200072");
        STATE_DISPENSING.add("10054");
        STATE_DISPENSING.add("11000");

        STATE_SEND_POST = new HashSet<>();
        STATE_SEND_POST.add("10034");
        STATE_SEND_POST.add("10035");
    }

    public HuameiExpressDetail(){}

    public HuameiExpressDetail(JDTranceDTO dto){
        this.routeProvinceName = dto.getRouteProvinceName();
        this.routeCityName = dto.getRouteCityName();
        this.operationRemark = dto.getOperationRemark();
        this.operationTime = dto.getOperationTime();
        this.operateSiteId = dto.getOperateSiteId();
        this.orderId = dto.getOrderId();
        this.operationTitle = dto.getOperationTitle();
        this.routeDistrictName = dto.getRouteDistrictName();
        this.categoryName = dto.getCategoryName();
        this.routeAddress = dto.getRouteAddress();
        this.waybillCode = dto.getWaybillCode();
        this.state = dto.getState();
        this.category = dto.getCategory();
        this.operateSite = dto.getOperateSite();
    }
}
