package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexQianbs;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.vo.CodexQianbsUploadImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 仟佰岁药品信息表
 * @Author: lty
 * @Date: 2023-03-20
 */
public interface CodexQianbsMapper extends BaseMapper<CodexQianbs> {

    IPage<CodexQianbs> queryPageList(@Param("codex") CodexQuery codexQuery, IPage<CodexQianbs> page);

    void saveQianbsList(@Param("list")List<CodexQianbs> qianbsList);

    List<CodexQianbs> getAllInfoUnUpload();

    CodexQianbs getAllInfoById(@Param("baseCodexId") Long codexId);

    CodexQianbs getAllInfoById(@Param("baseCodexId") String codexId);

    CodexQianbs getByCodeAndMenuId(@Param("code") String code,
                                   @Param("menuId") Integer menuId);

    IPage<CodexQianbsUploadImage> listImageNotUpload(IPage<CodexQianbsUploadImage> page);
}
