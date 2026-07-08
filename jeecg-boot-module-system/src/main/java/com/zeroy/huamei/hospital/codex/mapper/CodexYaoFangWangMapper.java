package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexYaoFangWang;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 药房网药品信息表
 * @Author: qyw
 * @Date: 2026-03-16
 */
public interface CodexYaoFangWangMapper extends BaseMapper<CodexYaoFangWang> {

    IPage<CodexYaoFangWang> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexYaoFangWang> page);

    void saveYaoFangWangList(@Param("list")List<CodexYaoFangWang> qianbsList);

    List<CodexYaoFangWang> getAllInfoUnUpload();

    CodexYaoFangWang getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexYaoFangWang getAllInfoById(@Param("baseCodexId") String codexId);

    CodexYaoFangWang getByCodeAndMenuId(@Param("code") String code,
                                   @Param("menuId") Integer menuId);

}
