package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.YaoFangWangPharmaceuticalsDTO;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexYaoFangWang;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @Description: 药房网药品信息表
 * @Author: qyw
 * @Date: 2026-03-16
 */
public interface ICodexYaoFangWangService extends IService<CodexYaoFangWang> {

    IPage<CodexYaoFangWang> queryPageList(CodexQuery codexQuery);

    void importPharmaceuticals(List<YaoFangWangPharmaceuticalsDTO> yaoFangWangPharmaceuticalsDTOS);

    List<CodexYaoFangWang> getAllInfoUnUpload();

    CodexYaoFangWang getAllInfoById(Long codexId);

    CodexYaoFangWang getAllInfoById(String codexId);

    Result<?> updateExcel(MultipartFile file, Integer menuId);

    void interviewData(String dto);

    void prescriptionPayNotify(String outTradeNo);
}
