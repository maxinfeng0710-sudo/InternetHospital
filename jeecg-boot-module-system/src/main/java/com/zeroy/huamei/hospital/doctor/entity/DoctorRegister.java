package com.zeroy.huamei.hospital.doctor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.doctor.dto.DoctorBaseDTO;
import com.zeroy.huamei.hospital.doctor.dto.DoctorLicenseDTO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

@Data
@TableName("doctor_register")
@EqualsAndHashCode(callSuper = false)
public class DoctorRegister {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 微信open_id
     */
    private String openId;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 医院
     */
    private String hospital;

    /**
     * 行政科室
     */
    private String department;

    /**
     * 职称
     */
    private String title;

    /**
     * 专业方向——对应后台维护的科室ID
     */
    private Long organizationId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 身份证号
     */
    private String idCardNumber;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 是否生效
     */
    private Boolean isEnabled;

    /**
     * 审核状态
     */
    private Integer state;


    /**
     * 拒绝原因
     */
    private String reasonRejection;

    /**
     * 拒绝原因时间
     */
    private Date reasonRejectionDate;

    public static final int STATE_WAIT = 0;
    public static final int STATE_PASS = 1;
    public static final int STATE_REJECT = 2;


    public DoctorRegister(){}

    public DoctorRegister(DoctorBaseDTO dto){
        this.openId = dto.getOpenId();
        this.phone = dto.getPhone();
        this.hospital = dto.getHospital();
        this.department = dto.getDepartment();
        this.title = dto.getTitle();
        this.organizationId = dto.getOrganizationId();
        this.createTime = new Date();
        this.isEnabled = true;
        this.state = STATE_WAIT;
    }

    public DoctorRegister updateInfo(DoctorBaseDTO dto){
        this.phone = dto.getPhone();
        this.hospital = dto.getHospital();
        this.department = dto.getDepartment();
        this.title = dto.getTitle();
        this.organizationId = dto.getOrganizationId();
        this.isEnabled = true;
        this.state = STATE_WAIT;
        this.createTime = new Date();
        return this;
    }

    public DoctorRegister updateInfo(DoctorLicenseDTO dto){
        this.name = dto.getName();
        this.idCardNumber = dto.getIdCardNumber();
        this.isEnabled = true;
        this.state = STATE_WAIT;
        this.createTime = new Date();
        return this;
    }


    public DoctorRegister(ZeroyDoctorListVO dto){
        this.phone = dto.getTelephone();
        this.hospital = dto.getHospital();
        this.department = dto.getDepartment();
        this.title = dto.getProfessionalTitle();
        this.organizationId = dto.getOrganizationId();
        this.createTime = new Date();
        this.isEnabled = true;
        this.name = dto.getName();
        this.idCardNumber = dto.getIdCard();
        this.openId = dto.getOpenId();
        this.state = STATE_WAIT;
    }

    public DoctorRegister doctorRegisterUpdate(ZeroyDoctorListVO dto){
        this.phone = dto.getTelephone();
        this.hospital = dto.getHospital();
        this.department = dto.getDepartment();
        this.title = dto.getProfessionalTitle();
        this.organizationId = dto.getOrganizationId();
        this.isEnabled = true;
        this.createTime = new Date();
        this.name = dto.getName();
        this.idCardNumber = dto.getIdCard();
        this.openId = dto.getOpenId();
        if(StringUtils.isNoneBlank(dto.getType())){
            this.state = STATE_WAIT;
        }
        return this;
    }

}
