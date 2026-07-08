package com.zeroy.huamei.hospital.doctor.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegisterFile;
import lombok.Data;

@Data
public class DoctorRegisterFileVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件路径new
     */
    private String url;

    public DoctorRegisterFileVO(){}

    public DoctorRegisterFileVO(DoctorRegisterFile file){
        this.id = file.getId();
        this.filePath = file.getFilePath();
        this.url = file.getFilePath();
    }
}
