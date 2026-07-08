package com.zeroy.huamei.hospital.codex.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.codex.entity.*;

import java.util.List;


public interface ICodexBaseFileService extends IService<CodexBaseFile> {

    List<CodexBaseFile> listByBaseIds(List<Long> baseIds);

    void updateFile(CodexQianbs codex);

    void updateFile(CodexWeibaoAggregate codex);

    void updateFile(List<CodexBaseFile> list);

    void removeFile(Long baseId);

    void updateFile(CodexYuanLi codex);

    void updateFile(CodexShuWeiKang codex);

    void updateFile(CodexQiChengXing codex);

    void updateFile(CodexYaoFangWang codex);

    void updateFile(CodexDingDang codex);
}
