package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.codex.entity.CodexMuk;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Description: 睦康药品信息表
 * @Author: lty
 * @Date: 2023-09-15
 */
public interface ICodexMukService extends IService<CodexMuk> {

    IPage<CodexMuk> queryPageList(CodexQuery codexQuery);

    Result<?> importExcel(MultipartFile file, Integer menuId);

    List<CodexMuk> getAllInfoUnUpload();

    CodexMuk getAllInfoById(Long codexId);

    Result<?> updateExcel(MultipartFile file, Integer menuId);
}
