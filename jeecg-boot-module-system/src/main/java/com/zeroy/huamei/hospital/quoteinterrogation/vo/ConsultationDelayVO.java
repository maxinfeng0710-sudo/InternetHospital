package com.zeroy.huamei.hospital.quoteinterrogation.vo;


import lombok.Data;
import javax.validation.constraints.NotNull;

/**
 * 患者咨询延期对象
 */
@Data
public class ConsultationDelayVO {


    /**
     * 问诊ID
     */
    @NotNull(message = "问诊ID不可为空！")
    private String quoteInterrogationId;
    /**
     * 延长时长
     */
    private Integer duration;


}
