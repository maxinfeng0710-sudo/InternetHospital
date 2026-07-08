package com.zeroy.huamei.hospital.jdXianXia.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.jdXianXia.entity.JdXianXia;
import com.zeroy.huamei.hospital.jdXianXia.vo.JdXianXiaVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;


public interface JdXianXiaMapper extends BaseMapper<JdXianXia> {
    List<JdXianXia> jdXianXias(@Param("diagId") String diagId);

    List<JdXianXiaVO> jdXianXiaVOList(@Param("page") Page<JdXianXiaVO> page);
}
