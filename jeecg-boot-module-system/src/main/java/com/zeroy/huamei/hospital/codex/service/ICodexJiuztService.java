package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;

/**
 * @Description: 九州通药品信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
public interface ICodexJiuztService extends IService<CodexJiuzt> {

    boolean add(CodexJiuzt codexJiuzt);

    IPage<CodexJiuzt> queryPageList(CodexQuery codexJiuzt);

    ModelAndView exportXls(CodexQuery codexJiuzt, String title);

    Result<?> importExcel(MultipartFile request, Integer menuId);

    Result<?> syncExcel(MultipartFile file, Integer menuId);

    CodexJiuzt getAllInfoById(Long baseCodexId);

    Map<String, Long> getCodeIdMap(List<CodexJiuzt> codex);

    List<CodexJiuzt> listByCodes(List<String> offCodes);

    void addCodex(List<CodexJiuzt> list);

    void updateCodex(List<CodexJiuzt> list);

    List<CodexJiuzt> getAllInfoUnUpload();
}
