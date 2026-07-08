package com.zeroy.huamei.hospital.doctor.vo;

import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import lombok.Data;

@Data
public class QueryAddressWhenPrescribeVO {



    /**
     * 1 已确认 0未确认
     */
    private Integer statue;


    PersonAddress personAddress;

    PersonAddress personAddressOld;


}
