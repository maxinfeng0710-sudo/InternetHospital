package com.zeroy.huamei.hospital.zeroyOrganization.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import lombok.Data;

import java.io.Serializable;

@Data
public class ZeroyOrganizationVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

	/**名称*/
    private String organizationName;

    public ZeroyOrganizationVO(){}

    public ZeroyOrganizationVO(ZeroyOrganization organization){
        this.id = organization.getId();
        this.organizationName = organization.getOrganizationName();
    }
}
