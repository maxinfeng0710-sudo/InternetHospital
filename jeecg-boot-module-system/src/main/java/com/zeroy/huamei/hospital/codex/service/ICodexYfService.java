package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.zeroy.huamei.hospital.api.weiBao.dto.PayNotifyDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexYf;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @Description: 汇方千草药品信息表
 * @Author: qyw
 * @Date: 2024-03-11
 */
public interface ICodexYfService extends IService<CodexYf> {

    IPage<CodexYf> queryPageYfList(CodexQuery codexQuery);

    IPage<CodexYf> queryPageList(CodexQuery codexQuery) throws IOException;

    Result<?> importExcel(MultipartFile file, Integer menuId);

    List<CodexYf> getAllInfoUnUpload();

    CodexYf getAllInfoById(Long codexId);

    void prescriptionPayNotify(String outTradeNo);
}
