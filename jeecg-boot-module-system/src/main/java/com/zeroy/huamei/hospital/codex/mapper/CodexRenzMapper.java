package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexRenz;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 仁正药品信息表
 * @Author: lty
 * @Date: 2023-09-13
 */
public interface CodexRenzMapper extends BaseMapper<CodexRenz> {

    IPage<CodexRenz> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexRenz> page);

    void saveRenzList(@Param("list")List<CodexRenz> fusxList);

    List<CodexRenz> getAllInfoUnUpload();

    CodexRenz getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexRenz getByCodeAndMenuId(@Param("code") String code,
                                 @Param("menuId") Integer menuId);
}
