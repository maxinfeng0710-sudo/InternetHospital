package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexShuWeiKang;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.vo.CodexShuWeiKangUploadImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 数维康药品信息表
 * @Author: mxf
 * @Date: 2025/11/21
 */
public interface CodexShuWeiKangMapper extends BaseMapper<CodexShuWeiKang> {

    IPage<CodexShuWeiKang> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexShuWeiKang> page);

    void saveShuWeiKangList(@Param("list")List<CodexShuWeiKang> qianbsList);

    List<CodexShuWeiKang> getAllInfoUnUpload();

    CodexShuWeiKang getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexShuWeiKang getAllInfoById(@Param("baseCodexId") String codexId);

    CodexShuWeiKang getByCodeAndMenuId(@Param("code") String code,
                                   @Param("menuId") Integer menuId);

    IPage<CodexShuWeiKangUploadImage> listImageNotUpload(IPage<CodexShuWeiKangUploadImage> page);
}
