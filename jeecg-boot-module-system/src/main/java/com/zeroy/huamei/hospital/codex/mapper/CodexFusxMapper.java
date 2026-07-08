package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexFusx;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 福寿享药品信息表
 * @Author: lty
 * @Date: 2023-04-17
 */
public interface CodexFusxMapper extends BaseMapper<CodexFusx> {

    IPage<CodexFusx> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexFusx> page);

    void saveFusxList(@Param("list")List<CodexFusx> fusxList);

    List<CodexFusx> getAllInfoUnUpload();

    CodexFusx getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexFusx getByCodeAndMenuId(@Param("code") String code,
                                 @Param("menuId") Integer menuId);
}
