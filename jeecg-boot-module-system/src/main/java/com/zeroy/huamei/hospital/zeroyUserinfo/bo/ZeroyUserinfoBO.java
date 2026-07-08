package com.zeroy.huamei.hospital.zeroyUserinfo.bo;

import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import lombok.Data;

/**
 * @Description: 医生业务对象
 */
@Data
public class ZeroyUserinfoBO extends ZeroyUserinfo {

    private Boolean isSystemAdmin;
    private Boolean isHospitalAdmin;
    private Long institutionId;

    public boolean checkSystemAdmin() {
        if (null == isSystemAdmin) {
            return false;
        }
        return isSystemAdmin;
    }

    public boolean checkHospitalAdmin() {
        if (null == isHospitalAdmin) {
            return false;
        }
        return isHospitalAdmin;
    }

}
