package com.zeroy.huamei.hospital.address.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.hospital.address.entity.RegionalTable;
import com.zeroy.huamei.hospital.address.vo.RegionalTableVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 地区
 * @Author: qyw
 * @Date:   2024-11-21
 */
public interface RegionalTableMapper extends BaseMapper<RegionalTable> {

    List<RegionalTableVO> regionalTableVOList(@Param("code") String code);

}
