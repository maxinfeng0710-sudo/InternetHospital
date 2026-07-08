package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.codex.entity.CodexFusx;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Description: 福寿享药品信息表
 * @Author: lty
 * @Date: 2023-04-17
 */
public interface ICodexFusxService extends IService<CodexFusx> {

    IPage<CodexFusx> queryPageList(CodexQuery codexQuery);

    Result<?> importExcel(MultipartFile file, Integer menuId);

    List<CodexFusx> getAllInfoUnUpload();

    CodexFusx getAllInfoById(Long codexId);

    Result<?> updateExcel(MultipartFile file, Integer menuId);
}
