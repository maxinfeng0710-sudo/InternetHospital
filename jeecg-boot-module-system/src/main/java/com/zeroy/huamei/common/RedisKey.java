package com.zeroy.huamei.common;

public interface RedisKey {

    // 患者是否在IM内。患者在IM内心跳维持该KEY
    String IM_ONLINE_PATIENT_KEY = "IM:ONLINE:PATIENT:";

    // 未被接诊的患者ID
    String PATIENT_UNTREATED = "PATIENT:UNTREATED:";

    // 未被接诊的患者ID
    String PATIENT_REGISTER = "PATIENT:REGISTER:";

    String SHORT_MESSAGE_CODE_PREFIX = "message:code:";

    String SHORT_MESSAGE_RATE_LIMIT_PREFIX = "message:ratelimitprefix:";

    String ROOM_KEY = "IM:ROOM:";

    String SHORT_MESSAGE_CODE_CA_PREFIX = "message:cacode:";

    String SHORT_MESSAGE_COUNT_CA_PREFIX  = "message:cacount:";

    String SHORT_MESSAGE_COUNT_CODE_PREFIX  = "message:regSendCount:";

    //医生通知离线患者
    String PERSON_FRIEND = "preson:feiend:";

    //患者通知离线医生
    String DOCTOR_FRIEND = "doctor:feiend:";

}
