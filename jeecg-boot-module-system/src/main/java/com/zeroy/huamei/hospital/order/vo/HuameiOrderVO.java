package com.zeroy.huamei.hospital.order.vo;

import cn.hutool.core.date.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.vo.PersonAddressVO;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.doctor.common.DoctorHelper;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.express.vo.HuameiExpressDetailVO;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionForPatientVO;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpressDetail;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Data
public class HuameiOrderVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 地址信息
    private PersonAddressVO address;

    // 快递信息
    private List<HuameiExpressDetailVO> express;

    // 处方信息
    private PrescriptionForPatientVO prescription;

    // 药品总价
    private BigDecimal medicalAmount;

    private Integer medicalSource;

    // 运费
    private String expressAmount;

    // AIA定制服务费
    private BigDecimal commissionFee;

    // AIA定制服务费状态
    private Integer feeStatus;

    // AIA定制服务费+商品总价
    private BigDecimal totalAmountAi;

    // 总价
    private BigDecimal totalAmount;

    // 商品优惠金额
    private BigDecimal medicalDiscount;
    // 物流优惠金额
    private BigDecimal expressDiscount;

    @JsonIgnore
    private Integer orderStatus;

    @JsonIgnore
    private Integer prescriptionStatus;

    @JsonIgnore
    private Integer expressState;

    private Integer status;

    // 配送方式：1.同城配送；2.物流配送
    private Integer deliveryType;

    /**渠道类别**/
    private String channelType;

    /**退款备注信息**/
    private String refundRemark;

    /**
     * 是否支持线上退款（true-支持，false-不支持）
     */
    private Boolean supportOnlineRefund;

    /**
     * 是否支持用户发货前取消订单（true-支持，false-不支持）
     */
    private Boolean supportCancelBeforeDelivery;

    /**
     * o2o 配送员轨迹地址
     */
    private String deliverLocationUrl;

    /**
     * o2o 骑手电话
     */
    private String riderMobile;

    /**
     * 物流公司
     */
    private String logisticsCompany;

    /**
     * 送达时间
     */
    private String deliveryTime;

    /**
     * 是否替换过地址
     */
    private Boolean isReplace;

    /**
     * 问诊渠道
     */
    private String source;

    // 1-待支付；2-配货中；3-配送中；8-已完成；9-已过期 10 退款
    public Integer getStatus(){
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_FIFTEEN) {
            return 15;
        }
        if (prescriptionStatus == ConstantUtil.PRESCRIPTION_STATUS_EXPIRED) {
            return 9;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID) {
            return 1;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressState == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING) {
            return 2;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressState == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING) {
            return 3;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressState == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST) {
            return 8;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND) {
            return 10;
        }
        return -1;
    }

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    public HuameiOrderVO(){}

    public HuameiOrderVO(HuameiOrder order, Prescription prescription){
        this.id = order.getId();
        this.medicalAmount = order.getMedicalAmount();
        if (prescription.getMedicalSource() == CodexBase.SOURCE_RENZ) {
            this.expressAmount = "到付";
        } else {
            if (order.getExpressAmount() == null) {
                this.expressAmount = "";
            } else {
                this.expressAmount = order.getExpressAmount().stripTrailingZeros().toPlainString();
            }
        }
        this.medicalDiscount = order.getInsuranceClaim().add(order.getMedicalDiscount()).stripTrailingZeros();
        this.expressDiscount = order.getExpressDiscount().stripTrailingZeros();
        this.totalAmount = order.getTotalAmount().stripTrailingZeros();
        this.prescription = new PrescriptionForPatientVO();
        this.prescription.setPdfPath(prescription.getPdfPath());
        this.prescription.setOpenDoctorName(DoctorHelper.getDoctorNameById(prescription.getOpenDoctorId()));
        this.prescription.setExamineDoctor(DoctorHelper.getDoctorNameById(prescription.getExamineDoctorId()));
        this.prescription.setReviewDoctor(DoctorHelper.getDoctorNameById(prescription.getReviewDoctorId()));
        this.endTime = DateUtil.offsetDay(order.getCreateTime(),3);
        this.orderStatus = order.getStatus();
        this.prescriptionStatus = prescription.getStatus();
        this.expressState = prescription.getExpressStatus();
        this.medicalSource = prescription.getMedicalSource();
        this.commissionFee = Optional.ofNullable(order.getCommissionFee())
                .map(fee -> fee.stripTrailingZeros().toPlainString())
                .map(BigDecimal::new)
                .orElse(BigDecimal.ZERO);
    }

    public void setAddress(PersonAddress address){
        this.address = new PersonAddressVO();
        this.address.setLocation(address.getLocation());
        this.address.setRecipient(address.getRecipient());
        this.address.setHouseNumber(address.getHouseNumber());
        this.address.setPhone(address.getPhone());
    }

    public void setExpress(HuameiExpressDetail huameiExpressDetail){
        if (huameiExpressDetail == null) {
            return;
        }
        if (this.express == null) {
            this.express = new ArrayList<>();
        }
        HuameiExpressDetailVO express = new HuameiExpressDetailVO();
        express.setWaybillCode(huameiExpressDetail.getWaybillCode());
        express.setOperationRemark(huameiExpressDetail.getOperationRemark());
        express.setOperationTime(huameiExpressDetail.getOperationTime());
        express.setRouteCityName(huameiExpressDetail.getRouteCityName());
        express.setRouteProvinceName(huameiExpressDetail.getRouteProvinceName());

        this.express.add(express);
    }

    public void setExpress(WeibaoExpressDetail weibaoExpressDetail){
        if (weibaoExpressDetail == null) {
            return;
        }
        if (this.express == null) {
            this.express = new ArrayList<>();
        }
        HuameiExpressDetailVO express = new HuameiExpressDetailVO();
        express.setWaybillCode(weibaoExpressDetail.getDeliveryExpressNbr());
        express.setOperationRemark(weibaoExpressDetail.getOperationRemark());
        express.setOperationTime(weibaoExpressDetail.getOperationTime());

        this.express.add(express);
    }

    public void setExpress(HuameiExpress huameiExpress){
        if (huameiExpress == null) {
            return;
        }
        if (this.express == null) {
            this.express = new ArrayList<>();
        }
        HuameiExpressDetailVO express = new HuameiExpressDetailVO();
        express.setWaybillCode(huameiExpress.getDeliveryWaybillCode());
        express.setOperationRemark(huameiExpress.getDelivery());

        this.express.add(express);
    }

}
