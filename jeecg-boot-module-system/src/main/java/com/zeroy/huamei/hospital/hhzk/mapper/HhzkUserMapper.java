package com.zeroy.huamei.hospital.hhzk.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.hospital.hhzk.entity.HhzkUser;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/14
 */
@DS("hmService")
public interface HhzkUserMapper extends BaseMapper<HhzkUser> {
    @Select("SELECT state FROM `hhzk_user` WHERE username =#{username} ")
    String getUserState(String username);

    @Select("SELECT salt FROM `hhzk_user` WHERE username =#{username} ")
    String getUserSalt(String username);

    @Select("SELECT id,username,created_time,state FROM hhzk_user WHERE state =#{state}")
    List<HhzkUser> listUserState(String state);
}
