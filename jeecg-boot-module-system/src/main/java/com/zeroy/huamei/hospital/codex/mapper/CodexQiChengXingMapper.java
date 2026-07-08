package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexQiChengXing;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.vo.CodexQiChengXingUploadImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 启程星药品信息表
 * @Author: mxf
 * @Date: 2025-12-26
 */
public interface CodexQiChengXingMapper extends BaseMapper<CodexQiChengXing> {

    IPage<CodexQiChengXing> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexQiChengXing> page);

    void saveQiChengXingList(@Param("list")List<CodexQiChengXing> qianbsList);

    List<CodexQiChengXing> getAllInfoUnUpload();

    CodexQiChengXing getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexQiChengXing getAllInfoById(@Param("baseCodexId") String codexId);

    CodexQiChengXing getByCodeAndMenuId(@Param("code") String code,
                                   @Param("menuId") Integer menuId);

    IPage<CodexQiChengXingUploadImage> listImageNotUpload(IPage<CodexQiChengXingUploadImage> page);
}
