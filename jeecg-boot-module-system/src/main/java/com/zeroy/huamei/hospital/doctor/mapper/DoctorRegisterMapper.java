package com.zeroy.huamei.hospital.doctor.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.doctor.entity.DoctorRegister;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import org.apache.ibatis.annotations.Param;

/**
 * @author lty
 */
public interface DoctorRegisterMapper extends BaseMapper<DoctorRegister> {
    DoctorRegister getByOpenId(@Param("openId") String openId);

    IPage<DoctorRegisterPageVO> queryPageList(Page<DoctorRegisterPageVO> page);

    DoctorRegisterPageVO queryEnroll(@Param("phone") String phone);
}
