package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexMuk;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 睦康药品信息表
 * @Author: lty
 * @Date: 2023-09-15
 */
public interface CodexMukMapper extends BaseMapper<CodexMuk> {

    IPage<CodexMuk> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexMuk> page);

    void saveMukList(@Param("list")List<CodexMuk> fusxList);

    List<CodexMuk> getAllInfoUnUpload();

    CodexMuk getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexMuk getByCodeAndMenuId(@Param("code") String code,
                                @Param("menuId") Integer menuId);
}
