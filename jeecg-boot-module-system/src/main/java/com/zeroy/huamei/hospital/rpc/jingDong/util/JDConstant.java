package com.zeroy.huamei.hospital.rpc.jingDong.util;

public class JDConstant {
    // 客户编码，长度1-32；orderOrigin为 1 或者2时必填；与下单时使用的客户编码保持一致
    public static final String CUSTOMER_CODE = "010K11266154";
    // 下单来源；枚举值：0-c2c；1-b2c；2-c2b；与下单时的入参保持一致；详细说明查看
    public static final int ORDER_ORIGIN = 1;

    // 产品类型：特惠送
    public static final String PRODUCT_CODE_1 = "ed-m-0001";

    // 产品类型：特快送
    public static final String PRODUCT_CODE_2 = "ed-m-0002";

    // 下单备注
    public static final String ORDER_REMARK = "";
    // 1-寄付现结；2-到付现结；3-月结；
    public static final int ORDER_SETTLE_TYPE = 3;

    // 拖寄物描述
    public static final String CARGO_DEFAULT_NAME = "药品";
    // 件数（包裹数）
    public static final int CARGO_DEFAULT_QUANTITY = 1;
    // 重量，单位：kg
    public static final int CARGO_DEFAULT_WEIGHT = 1;
    // 体积，单位：cm³
    public static final int CARGO_DEFAULT_VOLUME = 1000;

    //用户取消
    public static final String CANCEL_ONE = "1";

    //枚举值：orderOrigin=0时此处传0；orderOrigin=1或2时此处传1。
    public static final int CANCEL_TYPE = 1;
}
