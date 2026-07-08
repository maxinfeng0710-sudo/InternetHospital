package com.zeroy.huamei.hospital.patient.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("zeroy_person")
public class Patient {
    @TableId
    private String personId;

    private String name;
    private String sex;
    private String idcardno;
}
