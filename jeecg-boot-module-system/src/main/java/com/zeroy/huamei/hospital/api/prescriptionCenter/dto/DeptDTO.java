package com.zeroy.huamei.hospital.api.prescriptionCenter.dto;

import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import lombok.Data;

@Data
public class DeptDTO {
    private Integer No;
    private String Code;
    private String Name;
    private String Category;
    private String Address;
    private String ParentCode;

    public DeptDTO(){}

    public DeptDTO(ZeroyOrganization organization){
        this.Code = organization.getId().toString();
        this.Name = organization.getOrganizationName();
        // 1-临床；2-行政；3-医技；20-其他
        this.Category = "1";
        // 上级科室的编码，⾮名称，若没有的话，则填写⽆或空字符串
        this.ParentCode = "";
    }
}
