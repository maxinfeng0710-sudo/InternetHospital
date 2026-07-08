package com.zeroy.huamei.hospital.quoteinterrogation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class QuoteInterrogationLastInfoVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 上次就诊时间
     */
    @Excel(name = "上次就诊时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "上次就诊时间")
    private Date lastConsultationTime;
    /**
     * 上次就诊医院
     */
    @Excel(name = "上次就诊医院", width = 15)
    @ApiModelProperty(value = "上次就诊医院")
    private String lastHospitalVisit;
    /**
     * 上次就诊诊断结论
     */
    @Excel(name = "上次就诊诊断结论", width = 15)
    @ApiModelProperty(value = "上次就诊诊断结论")
    private String lastDiagnosis;

    public QuoteInterrogationLastInfoVO(){}

    public QuoteInterrogationLastInfoVO(QuoteInterrogation entity){
        this.lastDiagnosis = entity.getLastDiagnosis();
        this.lastHospitalVisit = entity.getLastHospitalVisit();
        this.lastConsultationTime = entity.getLastConsultationTime();

    }
}
