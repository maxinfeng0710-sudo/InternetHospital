package com.zeroy.huamei.hospital.quoteinterrogation.vo;

import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import lombok.Data;

import java.io.Serializable;

@Data
public class QuoteInterrogationIMVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String attachmentImage;
    private Integer interrogationType;
    private Integer number;

    public QuoteInterrogationIMVO(QuoteInterrogation entity){
        this.interrogationType = entity.getInterrogationType();
    }
}
