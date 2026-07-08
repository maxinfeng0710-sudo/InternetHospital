package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexDingDang;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 叮当药品信息表
 * @Author: qyw
 * @Date: 2024-03-11
 */
public interface CodexDingDangMapper extends BaseMapper<CodexDingDang> {

    IPage<CodexDingDang> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexDingDang> page);

    void saveDingDangList(@Param("list")List<CodexDingDang> qianbsList);

    List<CodexDingDang> getAllInfoUnUpload();

    CodexDingDang getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexDingDang getAllInfoById(@Param("baseCodexId") String codexId);

    CodexDingDang getByCodeAndMenuId(@Param("code") String code,
                                        @Param("menuId") Integer menuId);

    CodexDingDang getByCodeAndMenuIdInformation(@Param("code") String code);

    CodexDingDang getByCode(@Param("code") String code);
}
