package com.zeroy.huamei.hospital.rpc.prescriptionCenter.dto.prescription;

import com.alibaba.fastjson.annotation.JSONField;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import lombok.Data;
import org.apache.commons.lang.StringUtils;

@Data
public class PrescriptionCenterItemDTO {
    // 药品名称
    @JSONField(name = "Name")
    private String Name;
    // 药品编码
    @JSONField(name = "Code")
    private String Code;
    // 审方药品编码，空字符串
    @JSONField(name = "AuMedCode")
    private String AuMedCode;
    // 药品医保编码，空字符串
    @JSONField(name = "InsurCode")
    private String InsurCode;
    // 处⽅药品流⽔号
    @JSONField(name = "MedSerialNO")
    private String MedSerialNO;
    // 组号，空字符串
    @JSONField(name = "Group")
    private String Group;
    // 规格
    @JSONField(name = "Spec")
    private String Spec;
    // 单次量单位
    @JSONField(name = "DoseUnit")
    private String DoseUnit;
    // 单次量
    @JSONField(name = "Dose")
    private Double Dose;
    // 开药数量
    @JSONField(name = "Order")
    private Double Order;
    // 开药数量单位
    @JSONField(name = "OrderUnit")
    private String OrderUnit;
    // 频次代码
    @JSONField(name = "Freq")
    private String Freq;
    // 频次名称
    @JSONField(name = "FreqName")
    private String FreqName;
    // 给药途径代码
    @JSONField(name = "Usage")
    private String Usage;
    // 给药途径名称
    @JSONField(name = "UsageName")
    private String UsageName;
    // 药品⽣产⼚家
    @JSONField(name = "Manufacturer")
    private String Manufacturer;
    // 批准⽂号
    @JSONField(name = "ApprovalNO")
    private String ApprovalNO;
    // 单价 单位:元
    @JSONField(name = "Price")
    private Double Price;

    public PrescriptionCenterItemDTO(){}

    public PrescriptionCenterItemDTO(WesternPrescriptionItemVO item){
        this.Name = item.getGeneralName();
        this.Code = item.getBaseId().toString();
        this.AuMedCode = "";
        this.InsurCode = "";
        this.MedSerialNO = item.getId().toString();
        this.Group = "";
        this.Spec = item.getSpec();
        this.DoseUnit = item.getDoseUnit();
        this.Dose = item.getSecondaryDose().doubleValue();
        this.Order = item.getTotalDose().doubleValue();
        this.OrderUnit = StringUtils.isNotBlank(item.getUnit()) ? item.getUnit() : "件";
        this.Freq = item.getUseFrequency();
        this.FreqName = item.getUseFrequency();
        this.Usage = "";
        this.UsageName = "";
        this.Manufacturer = item.getProductArea();
        this.ApprovalNO = item.getApprovalNumber() == null ? "" : item.getApprovalNumber();
        this.Price = item.getRetailPrice().doubleValue();
    }
}
