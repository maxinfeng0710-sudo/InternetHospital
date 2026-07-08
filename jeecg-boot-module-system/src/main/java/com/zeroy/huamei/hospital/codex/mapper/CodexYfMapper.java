package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexYf;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 益丰药品信息表
 * @Author: qyw
 * @Date: 2024-03-11
 */
public interface CodexYfMapper extends BaseMapper<CodexYf> {

    IPage<CodexYf> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexYf> page);

    void saveYfList(@Param("list") List<CodexYf> fusxList);

    List<CodexYf> getAllInfoUnUpload();

    CodexYf getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexYf getByCodeAndMenuId(@Param("code") String code);
}
