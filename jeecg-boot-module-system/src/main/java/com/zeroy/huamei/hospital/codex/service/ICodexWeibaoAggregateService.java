package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoAggregate;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Description: 微保聚合药品信息表
 * @Author: lty
 * @Date: 2024-11-04
 */
public interface ICodexWeibaoAggregateService extends IService<CodexWeibaoAggregate> {

    IPage<CodexWeibaoAggregate> queryPageList(CodexQuery codexQuery);

    Result<?> importExcel(MultipartFile file, Integer menuId);

    List<CodexWeibaoAggregate> getAllInfoUnUpload();

    CodexWeibaoAggregate getAllInfoById(Long codexId);

    Result<?> updateExcel(MultipartFile file, Integer menuId);
}
