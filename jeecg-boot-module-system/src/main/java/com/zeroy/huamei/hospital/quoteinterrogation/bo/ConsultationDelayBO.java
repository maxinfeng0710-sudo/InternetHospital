package com.zeroy.huamei.hospital.quoteinterrogation.bo;

import lombok.Data;

/**
 * 患者咨询延期对象
 */
@Data
public class ConsultationDelayBO {


    /**
     * 剩余延长次数（一人最多两次）
     */
    private Integer durationCount;


    /**
     * 剩余延长次数是否继续提交
     */
    private Boolean durationBoolean;

    /**
     * 延长时长
     */
    private Integer duration;

}
