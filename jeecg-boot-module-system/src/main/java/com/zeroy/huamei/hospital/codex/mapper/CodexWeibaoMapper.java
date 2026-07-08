package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 微保药品信息表
 * @Author: lty
 * @Date: 2024-01-22
 */
public interface CodexWeibaoMapper extends BaseMapper<CodexWeibao> {

    IPage<CodexWeibao> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexWeibao> page);

    void saveWeibaoList(@Param("list")List<CodexWeibao> weibaoList);

    List<CodexWeibao> getAllInfoUnUpload();

    CodexWeibao getAllInfoById(@Param("baseCodexId") Long codexId);
}
