package com.zeroy.huamei.common.wx;

public enum SubscribeType {
    /**
     * 问诊接诊
     */
    INTERROGATION,
    /**
     * 处方审核通过
     */
    PRESCRIPTION,
    /**
     * 退款
     */
    REFUND,
    /**
     * 用药提醒
     */
    REMINDER,
    /**
     * 离线问诊提醒-患者
     */
    REMINDERSPERSON,
    /**
     * 离线问诊提醒-医生
     */
    DOCTORPERSON,

    /**
     * 待接诊提醒-医生
     */
    WITHRECEPTIONREMINDERS,
    /**
     * 待审方提醒-医生
     */
    REMINDERTOBEREVIEWED,
}
