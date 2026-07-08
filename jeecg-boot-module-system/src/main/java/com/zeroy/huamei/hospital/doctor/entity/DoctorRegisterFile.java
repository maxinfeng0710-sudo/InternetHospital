package com.zeroy.huamei.hospital.doctor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@Data
@TableName("doctor_register_file")
@EqualsAndHashCode(callSuper = false)
public class DoctorRegisterFile {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Date createTime;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 1-头像；2-身份证正面；3-身份证反面；4-执业证；5-资格证；6-职称证；7-手写签名照
     */
    private Integer fileType;

    /**
     * 1-生效；0-失效
     */
    private Boolean isEnabled;

    private Long registerId;

    public DoctorRegisterFile(){}

    public DoctorRegisterFile(String filePath){
        this.createTime = new Date();
        this.filePath = filePath;
        this.isEnabled = true;
    }

    public static final int FILE_TYPE_AVATAR = 1;
    public static final int FILE_TYPE_ID_FRONT = 2;
    public static final int FILE_TYPE_ID_BACK = 3;
    public static final int FILE_TYPE_PROFESSIONAL = 4;
    public static final int FILE_TYPE_QUALIFICATION = 5;
    public static final int FILE_TYPE_TITLE = 6;
    public static final int FILE_TYPE_SIGNATURE = 7;

}
