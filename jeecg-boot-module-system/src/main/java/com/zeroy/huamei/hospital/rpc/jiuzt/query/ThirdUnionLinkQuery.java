package com.zeroy.huamei.hospital.rpc.jiuzt.query;

import lombok.Data;
import org.jeecg.common.util.SpringContextHolder;

/**
 * 三方渠道跳转链接查询参数
 *
 * @author lty
 */
@Data
public class ThirdUnionLinkQuery {
    /**
     * 跳转链接类型：
     * confirmOrder: client/mall/#/confirmOrder?  --开放商城确认订单页跳转标识
     */
    private String apiType;
    /**
     * 域名环境类型：
     * dev: https://open-mall.dev.jk.com/     -- dev环境域名
     * test: https://open-mall.test.jk.com/   -- test环境域名
     * test2: https://open-mall.test2.jk.com/ -- test2环境域名
     * test3: https://open-mall.test3.jk.com/ -- test3环境域名
     * test4: https://open-mall.test4.jk.com/ -- test4环境域名
     * test5: https://open-mall.test5.jk.com/ -- test5环境域名
     * pre: https://open-mall.pre.jk.com/     -- pre环境域名
     * prod: https://open-mall.jk.com/        -- prod环境域名
     */
    private String domainType;
    /**
     * 三方用户ID
     */
    private Long userId;
    /**
     * 订单类型
     */
    private String orderType;
    /**
     * 订单编号
     */
    private String orderNumber;
    /**
     * 用药人id
     */
    private Integer patientId;
    /**
     * 问诊id
     */
    private String interviewId;
    /**
     * 收货地址id
     */
    private String receiverId;
    /**
     * 内部处方号
     */
    private String jztClaimNo;
    /**
     * 业务类型：
     * 900=自带处方流转订单
     */
    private String businessType;
    /**
     * 店铺Id
     */
    private String storeId;
    /**
     * 收货地址是否可调整:Y=可调整；N=不可调整
     */
    private String isModifiable;


    public ThirdUnionLinkQuery() {
    }

    public static ThirdUnionLinkQuery mockThirdUnionLinkQuery() {
        ThirdUnionLinkQuery query = new ThirdUnionLinkQuery();
        query.setApiType("confirmOrder");
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") || activeProfiles.equals("test")) {
            query.setDomainType("test");
        } else if (activeProfiles.equals("prod")) {
            query.setDomainType("prod");
        }
        query.setUserId(2205660000111026L);
        query.setOrderType("eRx");
        query.setPatientId(1016);
        query.setInterviewId("1123");
        query.setReceiverId("1126");
        query.setJztClaimNo("cc4657676-202206141422150783-2022061411386731");
        query.setBusinessType("900");
        query.setStoreId("2112220000002476");
        query.setIsModifiable(ThirdUnionLinkQuery.UNMODIFIABLE);
        return query;
    }

    public ThirdUnionLinkQuery(Long userId,
                               Integer patientId,
                               String jztClaimNo,
                               String shopId) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") || activeProfiles.equals("test")) {
            this.domainType = "test";
        } else if (activeProfiles.equals("prod")) {
            this.domainType = "prod";
        }
        this.businessType = BUSINESS_TYPE;
        this.orderType = ORDER_TYPE;
        this.isModifiable = ThirdUnionLinkQuery.MODIFIABLE;
        this.patientId = patientId;
        this.jztClaimNo = jztClaimNo;
        this.storeId = shopId;
        this.userId = userId;
    }

    private static final String MODIFIABLE = "Y";
    private static final String UNMODIFIABLE = "N";
    private static final String ORDER_TYPE = "eRx";
    private static final String BUSINESS_TYPE = "900";

    public static final String API_TYPE_CONFIRM = "confirmOrder";
    public static final String API_TYPE_DETAIL = "orderDetail";
}
