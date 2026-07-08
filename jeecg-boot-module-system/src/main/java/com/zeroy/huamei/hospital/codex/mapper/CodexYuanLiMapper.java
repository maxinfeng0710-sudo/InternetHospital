package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexYuanLi;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.vo.CodexYuanLiUploadImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 仟佰岁药品信息表
 * @Author: lty
 * @Date: 2023-03-20
 */
public interface CodexYuanLiMapper extends BaseMapper<CodexYuanLi> {

    IPage<CodexYuanLi> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexYuanLi> page);

    void saveYuanLiList(@Param("list")List<CodexYuanLi> qianbsList);

    List<CodexYuanLi> getAllInfoUnUpload();

    CodexYuanLi getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexYuanLi getAllInfoById(@Param("baseCodexId") String codexId);

    CodexYuanLi getByCodeAndMenuId(@Param("code") String code,
                                   @Param("menuId") Integer menuId);

    IPage<CodexYuanLiUploadImage> listImageNotUpload(IPage<CodexYuanLiUploadImage> page);
}
