package com.zeroy.huamei.hospital.patient.dto;

import lombok.Data;
@Data
public class RefundDTO {

    private String id;

    //1、线上退款 2、线下退款
    private String refundMethod;

    /**
     * 退款原因
     */
    private String refundReason;


    /**
     * 线上、后台操作标识
     */
    private String operationIdentifier;

    // 线上
    public static final String OPERATION_IDENTIFIER_ONE = "1";
    // 后台操作
    public static final String OPERATION_IDENTIFIER_TWO = "2";

    // 退款方式：线上退款
    public static final String REFUND_METHOD_ONLINE = "1";
    // 退款方式：线下退款
    public static final String REFUND_METHOD_OFFLINE = "2";

}
