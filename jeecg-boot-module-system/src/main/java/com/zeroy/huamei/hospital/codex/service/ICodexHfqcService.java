package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.codex.entity.CodexHfqc;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

/**
 * @Description: 汇方千草药品信息表
 * @Author: qyw
 * @Date: 2024-03-11
 */
public interface ICodexHfqcService extends IService<CodexHfqc> {

    IPage<CodexHfqc> queryPageList(CodexQuery codexQuery);

    Result<?> importExcel(MultipartFile file, Integer menuId);

    List<CodexHfqc> getAllInfoUnUpload();

    CodexHfqc getAllInfoById(Long codexId);

    Result<?> updateExcel(MultipartFile file, Integer menuId);
}
