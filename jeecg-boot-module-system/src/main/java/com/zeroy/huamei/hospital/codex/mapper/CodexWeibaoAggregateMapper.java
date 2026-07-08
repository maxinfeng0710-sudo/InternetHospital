package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoAggregate;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 微保聚合药品信息表
 * @Author: lty
 * @Date: 2024-11-04
 */
public interface CodexWeibaoAggregateMapper extends BaseMapper<CodexWeibaoAggregate> {

    IPage<CodexWeibaoAggregate> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexWeibaoAggregate> page);

    void saveWeibaoList(@Param("list")List<CodexWeibaoAggregate> qianbsList);

    List<CodexWeibaoAggregate> getAllInfoUnUpload();

    CodexWeibaoAggregate getByCodeAndMenuId(@Param("code") String code,
                                            @Param("menuId") Integer menuId);

    CodexWeibaoAggregate getAllInfoById(@Param("baseCodexId") Long codexId);
}
