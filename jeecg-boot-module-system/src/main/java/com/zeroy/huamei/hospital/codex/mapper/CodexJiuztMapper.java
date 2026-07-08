package com.zeroy.huamei.hospital.codex.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 药品基本信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
public interface CodexJiuztMapper extends BaseMapper<CodexJiuzt> {

    IPage<CodexJiuzt> queryPageList(@Param("codex") CodexQuery codexJiuzt, IPage<CodexJiuzt> page);

    void saveJiuztList(@Param("list")List<CodexJiuzt> jiuztList);

    CodexJiuzt selectByBaseCodexId(@Param("baseCodexId")Long baseCodexId);

    List<CodexJiuzt> getAllInfoUnUpload();
}
