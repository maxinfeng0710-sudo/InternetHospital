package com.zeroy.huamei.hospital.patient.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author lty
 */
@Data
public class WesternPrescriptionDetailVO {

    /**
     * 售价
     */
    private BigDecimal retailPrice;

    /**
     * 药物使用次剂量
     */
    private BigDecimal secondaryDose;

    /**
     * 药物使用总剂量
     */
    private BigDecimal totalDose;

    /**
     * 处方开立医师CA图片
     */
    private String openSeaImg;

    /**
     * 处方开立医师名
     */
    private String openUserName;

    /**
     * 处方审核药剂师CA图片
     */
    private String examineSeaImg;

    /**
     * 姓名
     */
    private String name;

    /**
     * 性别
     */
    private String sex;

    /**
     * 生日
     */
    private String birthday;

    //TODO 年龄需要查出来后处理一下
    /**
     * 年龄
     */
    private Integer age;

    /**
     * 取药科室机构名
     */
    private String organizationName;

    /**
     * 处方备注信息
     */
    private String remarks;

    /**
     * 诊断码
     */
    private String diagnosticCode;

    /**
     * 快递公司名
     */
    private String expressName;

    /**
     * 快递单号
     */
    private String expressNumber;

    /**
     * 发药状态
     * 0-未发药；1-已发药；2-已退药；3-已邮寄
     */
    private Integer dispensingState;

    /**
     * 取药方式
     * 0-自取；1-邮寄
     */
    private Integer takeMedicineWay;

    /**
     * 药房所属机构ID
     */
    private String organizationId;

    /**
     * 药房所属机构ID
     */
    private String pharmacyOrganizationId;

    /**
     * 药房所属机构名
     */
    private String pharmacyOrganizationName;

    /**
     * 药房地址
     */
    private String pharmacyAddress;

    /**
     * 收件人姓名
     */
    private String recipients;

    /**
     * 收件人电话
     */
    private String phone;

    /**
     * 收件人区域
     */
    private String admissionNumber;

    /**
     * 收件人地址
     */
    private String address;

    /**
     * 药品名
     */
    private String codexGeneralName;

    /**
     * 规格
     */
    private String spec;

    /**
     * 单价
     */
    private BigDecimal singlePrice;

    /**
     * 总价
     */
    private BigDecimal allPrice;

    /**
     *
     */
    private String outNumber;

}
