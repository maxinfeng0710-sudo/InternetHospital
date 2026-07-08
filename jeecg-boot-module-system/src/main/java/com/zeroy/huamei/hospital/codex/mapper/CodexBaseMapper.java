package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 药品基本信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
public interface CodexBaseMapper extends BaseMapper<CodexBase> {

    List<String> listTypes(@Param("menuId") Integer menuId,
                           @Param("source") Integer source);

    List<String> listYfTypes(@Param("menuId") Integer menuId,
                            @Param("source") Integer source);
}
