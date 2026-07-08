package com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.im.entity.Summary;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.common.BaseDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.common.YaoAnKangMedicationsDTO;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class YaoAnKangQuoteInterrogationDTO extends BaseDTO {
    // yao_an_kang_order_id
    private String thirdPartyId;
    // 问诊ID
    private Long quoteInterrogationId;
    // 主诉
    private String mainSuit;
    // 小结
    private String summary;
    // 电子处方笺地址，英文逗号分割
    private String ePrescription;

    private Date createTime;

    private List<YaoAnKangMedicationsDTO> medications;

    public YaoAnKangQuoteInterrogationDTO(){
        super();
    }

    public YaoAnKangQuoteInterrogationDTO(QuoteInterrogation quoteInterrogation, Summary summary){
        super();
        this.thirdPartyId = quoteInterrogation.getThirdPartyId();
        this.quoteInterrogationId = quoteInterrogation.getId();
        this.mainSuit = summary.getMainStatement();
        this.summary = summary.getSuggest();
        this.createTime = quoteInterrogation.getCreateTime();
    }

    public YaoAnKangQuoteInterrogationDTO(QuoteInterrogation quoteInterrogation, String ePrescription){
        super();
        this.thirdPartyId = quoteInterrogation.getThirdPartyId();
        this.quoteInterrogationId = quoteInterrogation.getId();
        this.mainSuit = quoteInterrogation.getInterrogationQuestion();
        this.summary = quoteInterrogation.getSuggest();
        this.ePrescription = ePrescription;
        this.createTime = quoteInterrogation.getCreateTime();
    }

    public JSONObject toJSON() {
        return JSONObject.parseObject(JSON.toJSONString(this));
    }

    public void addMedications(WesternPrescriptionItem item, CodexBase base) {
        if (medications == null) {
            medications = new ArrayList<>();
        }
        YaoAnKangMedicationsDTO medication = new YaoAnKangMedicationsDTO(item, base);
        medications.add(medication);
    }

    public void addMedications(WesternPrescriptionItem item,
                               CodexBase base,
                               String chineseName,
                               Boolean rx) {
        if (medications == null) {
            medications = new ArrayList<>();
        }
        YaoAnKangMedicationsDTO medication = new YaoAnKangMedicationsDTO(item, base, chineseName, rx);
        medications.add(medication);
    }

    public void addMedications(ChinesePrescriptionItem item, CodexBase base) {
        if (medications == null) {
            medications = new ArrayList<>();
        }
        YaoAnKangMedicationsDTO medication = new YaoAnKangMedicationsDTO(item, base);
        medications.add(medication);
    }
}
