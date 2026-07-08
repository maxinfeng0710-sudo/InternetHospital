package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexJingDongWz;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 京东药品信息表
 * @Author: lty
 * @Date: 2025-01-09
 */
public interface CodexJingDongWzMapper extends BaseMapper<CodexJingDongWz> {

    IPage<CodexJingDongWz> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexJingDongWz> page);

    void saveJingDongList(@Param("list")List<CodexJingDongWz> qianbsList);

    List<CodexJingDongWz> getAllInfoUnUpload();

    CodexJingDongWz getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexJingDongWz getAllInfoById(@Param("baseCodexId") String codexId);

    CodexJingDongWz getByCodeAndMenuId(@Param("code") String code,
                                   @Param("menuId") Integer menuId);

}
