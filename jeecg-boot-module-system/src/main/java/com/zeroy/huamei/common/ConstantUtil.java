package com.zeroy.huamei.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * 系统参数常量
 * @author lty
 */
@Component
public class ConstantUtil {

    public static String JIUZT_USER_SECRET = null;
    public static String JIUZT_APP_KEY = null;

    @Value("${jiuzt.user-secret}")
    private String userSecret;
    @Value("${jiuzt.app-key}")
    private String appKey;
    @PostConstruct
    public void init(){
        JIUZT_USER_SECRET = userSecret;
        JIUZT_APP_KEY = appKey;
    }

    /**
     * 处方状态：未提交
     */
    public static int PRESCRIPTION_STATUS_WAIT = 0;
    /**
     * 处方状态：已提交未审核
     */
    public static int PRESCRIPTION_STATUS_SUBMIT = 1;
    /**
     * 处方状态：已完成
     */
    public static int PRESCRIPTION_STATUS_FINISH = 2;
    /**
     * 处方状态：已拒绝
     */
    public static int PRESCRIPTION_STATUS_REFUSE = 3;
    /**
     * 处方状态：待复审
     */
    public static int PRESCRIPTION_STATUS_FIRST_CHECK = 4;

    /**
     * 处方状态：过期
     */
    public static int PRESCRIPTION_STATUS_EXPIRED = 9;

    /**
     * 处方状态：废弃
     */
    public static int PRESCRIPTION_STATUS_DISABLED = 99;

    /**
     * 处方监管状态：未推送
     */
    public static int PRESCRIPTION_HC_STATUS_NOT_UPLOAD = 0;

    /**
     * 处方监管状态：已推送
     */
    public static int PRESCRIPTION_HC_STATUS_UPLOAD = 1;

    /**
     * 处方监管状态：已核销
     */
    public static int PRESCRIPTION_HC_STATUS_VERIFICATION = 2;


    /**
     * 处方支付状态：未支付
     */
    public static int PRESCRIPTION_ORDER_STATUS_UNPAID = 0;
    /**
     * 处方支付状态：已支付
     */
    public static int PRESCRIPTION_ORDER_STATUS_PAID = 1;
    /**
     * 处方支付状态：已退费
     */
    public static int PRESCRIPTION_ORDER_STATUS_REFUND = 3;

    /**
     * 处方支付状态：已超时取消
     */
    public static int PRESCRIPTION_ORDER_STATUS_FOUR = 4;
    /**
     * 处方支付状态：已过期
     */
    public static int PRESCRIPTION_ORDER_STATUS_EXPIRE = 9;

    /**
     * 处方支付状态：退款中
     */
    public static int PRESCRIPTION_ORDER_STATUS_FIFTEEN = 15;

    /**
     * 处方物流状态：未发出
     */
    public static int PRESCRIPTION_EXPRESS_STATUS_WAITING = 0;
    /**
     * 处方物流状态：已发出
     */
    public static int PRESCRIPTION_EXPRESS_STATUS_DISPENSING = 1;
    /**
     * 处方物流状态：已退回
     */
    public static int PRESCRIPTION_EXPRESS_STATUS_SEND_BACK = 2;
    /**
     * 处方物流状态：已送达
     */
    public static int PRESCRIPTION_EXPRESS_STATUS_SEND_POST = 3;
    /**
     * 处方核销方式：药企物流配送
     */
    public static String PRESCRIPTION_DELIVERY_TYPE_ENTERPRISE_EXPRESS = "1";
    /**
     * 处方核销方式：药店物流配送
     */
    public static String PRESCRIPTION_DELIVERY_TYPE_PHARMACY_EXPRESS = "2";
    /**
     * 处方核销方式：自动失效
     */
    public static String PRESCRIPTION_DELIVERY_TYPE_EXPIRED = "4";

    /**
     * 问诊支付状态：未缴费
     */
    public static int QUOTE_INTERROGATION_M_STATUS_UNPAID = 0;
    /**
     * 问诊支付状态：已缴费
     */
    public static int QUOTE_INTERROGATION_M_STATUS_PAID = 1;
    /**
     * 问诊支付状态：已取消
     */
    public static int QUOTE_INTERROGATION_M_STATUS_CANCEL = 2;
    /**
     * 问诊支付状态：已退款
     */
    public static int QUOTE_INTERROGATION_M_STATUS_REFUND = 3;
    /**
     * 问诊接诊状态：待接诊
     */
    public static int QUOTE_INTERROGATION_STATE_WAITING = 0;
    /**
     * 问诊接诊状态：支付取消
     */
    public static int QUOTE_INTERROGATION_STATE_PAY_CANCEL = 1;
    /**
     * 问诊接诊状态：用户取消
     */
    public static int QUOTE_INTERROGATION_STATE_PATIENT_CANCEL = 2;
    /**
     * 问诊接诊状态：接诊中
     */
    public static int QUOTE_INTERROGATION_STATE_ONGOING = 3;
    /**
     * 问诊接诊状态：已完成
     */
    public static int QUOTE_INTERROGATION_STATE_FINISH = 4;
    /**
     * 问诊接诊状态：医生拒绝接诊
     */
    public static int QUOTE_INTERROGATION_STATE_DOCTOR_CANCEL = 5;
    /**
     * 问诊接诊状态：未支付
     */
    public static int QUOTE_INTERROGATION_STATE_UNPAID = 6;
    /**
     * 问诊接诊状态：医生超时未接诊
     */
    public static int QUOTE_INTERROGATION_STATE_ACCEPT_OVERDUE = 7;
    /**
     * 问诊接诊状态：管理员取消
     */
    public static int QUOTE_INTERROGATION_STATE_ADMIN_CANCEL = 9;

    /**
     * 问诊接诊状态：已开单据
     */
    public static int QUOTE_INTERROGATION_STATE_DAN_JU = 10;


    /**
     * 问诊接诊状态：京东中间状态
     */
    public static int QUOTE_INTERROGATION_STATE_ELEVEN = 11;

    /**
     * 问诊类型：图文
     */
    public static int QUOTE_INTERROGATION_TYPE_PICTURE = 1;
    /**
     * 问诊类型：视频
     */
    public static int QUOTE_INTERROGATION_TYPE_VIDEO = 2;
    /**
     * 问诊类型：电话
     */
    public static int QUOTE_INTERROGATION_TYPE_TELEPHONE = 3;

    /**
     * 消息状态：发送未收到
     */
    public static int MESSAGE_STATUS_SEND = 1;

    /**
     * 消息状态：在线直接接收
     */
    public static int MESSAGE_STATUS_RECEIVE = 0;

    /**
     * 消息状态：离线消息接收
     */
    public static int MESSAGE_STATUS_RECEIVE_OFFLINE = 2;

    /**
     * 消息状态：自身发送自身未读（系统自动发送的消息）
     */
    public static int MESSAGE_STATUS_SELF_SEND = 3;

    /**
     * 消息状态：自身发送自身已读（系统自动发送的消息）
     */
    public static int MESSAGE_STATUS_SELF_RECEIVE = 4;

    /**
     * 消息状态：定时提醒发送消息-已发送（消息状态变更）
     */
    public static int MESSAGE_STATUS_SELF_FIVE = 5;

    /**
     * 医患标识：自身发送自身已读（1：患者 2：医生）
     */
    public static String MESSAGE_DOCTOR_IDENTIFICATION = "2";

    /**
     * 医患标识：定时提醒发送消息（1：患者 2：医生）
     */
    public static String MESSAGE_PATIENT_IDENTIFICATION = "1";

    /**
     * 眼科支付状态已成功
     */
    public static int OPTOMETRY_STATUS_PAID = 1;
    /**
     * 眼科支付状态未成功
     */
    public static int OPTOMETRY_STATUS_UNPAID = 0;

    /**
     * 常用语 状态 1 显示
     */
    public static int DOCTOR_COMMON_PHRASES_STATUE_1 = 1;
    /**
     * 常用语 状态 0 删除
     */
    public static int DOCTOR_COMMON_PHRASES_STATUE_0 = 0;

    /**
     * 处方提交状态 状态 1 发送
     */
    public static int PRESCRIPTION_SEND_STATUE_1 = 1;
    /**
     * 处方提交状态 状态 0 未发送
     */
    public static int PRESCRIPTION_SEND_STATUE_0 = 0;

    /**
     * 泰康支付状态已成功
     */
    public static int TAIKANG_STATUS_PAID = 1;
    /**
     * 泰康支付状态已成功
     */
    public static int TAIKANG_STATUS_UNPAID = 0;


    /**
     * 问诊单提交状态 状态 1 提交
     */
    public static int QUOTEINTERROGATION_STATUE_1 = 1;
    /**
     * 问诊单提交状态 状态 0 未提交
     */
    public static int QUOTEINTERROGATION_STATUE_0 = 0;

    //药房网
    /**
     * 处方支付状态：已支付
     */
    public static int ORDER_STATUS_PAID = 1;

    /**
     * 处方支付状态：已退费
     */
    public static int ORDER_STATUS_REFUND = 2;


    /**
     * 处方物流状态：已发出
     */
    public static int EXPRESS_STATUS_DISPENSING = 3;

    /**
     * 处方物流状态：已送达
     */
    public static int EXPRESS_STATUS_SEND_POST = 4;


    /**
     * 处方物流状态：未发出
     */
    public static int EXPRESS_STATUS_WAITING = 5;

    /**
     * 处方物流状态：已退回
     */
    public static int EXPRESS_STATUS_SEND_BACK = 6;
}
